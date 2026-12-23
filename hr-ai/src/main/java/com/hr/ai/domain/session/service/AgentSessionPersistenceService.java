package com.hr.ai.domain.session.service;

import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.service.AgentTokenEncryptor;
import com.hr.ai.domain.analysis.dto.InquiryAnalysisRequest;
import com.hr.ai.domain.session.dto.AgentChatCompletion;
import com.hr.core.data.model.entity.agent.*;
import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.project.GitRepository;
import com.hr.core.data.repository.agent.AgentSessionMessageFileRepository;
import com.hr.core.data.repository.agent.AgentSessionMessageRepository;
import com.hr.core.data.repository.project.GitRepositoryRepository;
import com.hr.core.global.contract.FileStorage;
import com.hr.core.global.exception.ConflictException;
import com.hr.core.global.exception.DataNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 문의 대화의 실행 상태와 메시지를 트랜잭션 단위로 저장한다.
 */
@Service
@RequiredArgsConstructor
public class AgentSessionPersistenceService {

    private final AgentSessionMessageRepository agentSessionMessageRepository;
    private final AgentSessionMessageFileRepository agentSessionMessageFileRepository;
    private final GitRepositoryRepository gitRepositoryRepository;

    private final AgentTokenEncryptor agentTokenEncryptor;

    private final FileStorage fileStorage;

    /**
     * 문의 대화 실패 저장
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AgentChatCompletion fail(Long questionId) {
        // 이미 종료된 대화의 상태는 다시 변경하지 않는다.
        AgentSessionMessage question = question(questionId);
        AgentExecution execution = question.getAgentExecution();

        if (!AgentSessionService.ACTIVE.contains(execution.getStatus())) {
            return null;
        }

        // 내부 예외나 인증정보는 사용자 이벤트에 노출하지 않는다.
        execution.fail("CHAT_FAILED", "AI 답변을 완료하지 못했습니다.");
        // 답변이 없으므로 요청 메시지에 실행 시각을 남긴다.
        question.recordExecutionTiming();

        return completion(question, null);
    }

    /**
     * 문의 대화 실행 입력 구성
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public InquiryAnalysisRequest begin(Long questionId) {
        AgentSessionMessage question = question(questionId);
        AgentExecution execution = question.getAgentExecution();

        if (!"REQUESTED".equals(execution.getStatus())) {
            return null;
        }

        // 저장한 문의와 실제 실행 계정만 요청에 사용한다.
        Inquiry inquiry = execution.getInquiryProcessor().getInquiry();
        AgentAccount account = execution.getAgentAccount();
        String directory = gitRepositoryRepository.findFirstByProject_IdOrderBySortOrderAscIdAsc(inquiry.getProject().getId())
                .map(GitRepository::getLocalPath)
                .orElseThrow(() -> new ConflictException("클론한 프로젝트 Git 저장소가 없습니다."));

        List<AgentSessionMessageFile> files = agentSessionMessageFileRepository
                .findByAgentSessionMessage_IdInOrderByIdAsc(List.of(questionId));
        
        StringBuilder input = new StringBuilder("질문:\n").append(question.getContent());

        for (AgentSessionMessageFile link : files) {
            // 권한 확인 후 저장한 첨부만 작업 경로로 전달한다.
            input.append("\n첨부: ").append(link.getFile().getOriginalFileName()).append(" · ")
                    .append(fileStorage.originalPath(link.getFile()));
        }

        execution.start();
        return InquiryAnalysisRequest.builder().inquiryId(inquiry.getId())
                .agentType(execution.getAgentSession().getAgentType())
                .accessToken(agentTokenEncryptor.decrypt(account.getAccessToken()))
                .sessionId(execution.getAgentSession().getExternalSessionId()).workDirectory(directory)
                .title(inquiry.getTitle()).contents(inquiry.getContent()).addContents(input.toString()).build();
    }

    /**
     * 최종 대화 답변 저장
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AgentChatCompletion complete(Long questionId, AgentResponse<String> result) {
        // 답변과 실행 완료 상태를 함께 저장한다.
        AgentSessionMessage question = question(questionId);
        AgentExecution execution = question.getAgentExecution();
        AgentSession session = question.getAgentSession();
        // 답변 메시지에 사용할 종료 시각을 먼저 확정한다.
        execution.complete(result.getInputTokens(), result.getCachedInputTokens(), result.getOutputTokens());
        AgentSessionMessage answer = agentSessionMessageRepository.save(AgentSessionMessage.builder()
                .agentSession(session).agentExecution(execution).role("ASSISTANT").messageType(AgentSessionService.CHAT)
                .content(result.getData()).inputTokens(result.getInputTokens()).cachedInputTokens(result.getCachedInputTokens())
                .outputTokens(result.getOutputTokens())
                .startedAt(execution.getStartedAt())
                .completedAt(execution.getCompletedAt())
                .createdBy(execution.getUser().getLoginId())
                .build());
        session.connect(result.getSessionId(), LocalDateTime.now());

        return completion(question, answer.getId());
    }

    /**
     * Codex 외부 세션 ID 연결
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void connectExternalSession(Long questionId, String externalSessionId) {
        // Codex가 반환한 세션 ID를 질문의 세션에 바로 기록한다.
        AgentSession session = question(questionId).getAgentSession();
        session.connect(externalSessionId, LocalDateTime.now());
    }

    /**
     * 대화 완료 이벤트 데이터 구성
     */
    private AgentChatCompletion completion(AgentSessionMessage question, Long answerId) {
        // 수신자는 실행의 요청자이며, 계정 ID는 내부 사용량 저장에만 쓴다.
        AgentExecution execution = question.getAgentExecution();
        return AgentChatCompletion.builder()
                .loginId(execution.getUser().getLoginId())
                .accountId(execution.getAgentAccount().getId())
                .contents(AgentChatCompletion.Contents.builder()
                        .inquiryId(execution.getInquiryProcessor().getInquiry().getId().toString())
                        .sessionId(question.getAgentSession().getId().toString())
                        .executionId(execution.getId().toString())
                        .questionMessageId(question.getId().toString())
                        .answerMessageId(answerId == null ? null : answerId.toString())
                        .status(execution.getStatus())
                        .build())
                .build();
    }

    /**
     * 질문 조회
     */
    private AgentSessionMessage question(Long id) {
        return agentSessionMessageRepository.findById(id).orElseThrow(DataNotFoundException::new);
    }
}
