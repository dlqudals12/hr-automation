package com.hr.ai.domain.session.service;

import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.service.AgentTokenEncryptor;
import com.hr.ai.domain.analysis.dto.InquiryAnalysisRequest;
import com.hr.core.data.model.entity.agent.*;
import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.project.GitRepository;
import com.hr.core.data.repository.agent.AgentSessionMessageFileRepository;
import com.hr.core.data.repository.agent.AgentSessionMessageRepository;
import com.hr.core.data.repository.project.GitRepositoryRepository;
import com.hr.core.global.contract.FileStorage;
import com.hr.core.global.contract.SsePublisher;
import com.hr.core.global.exception.ConflictException;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.sse.SseEventType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AgentSessionPersistenceService {

    private final AgentSessionMessageRepository agentSessionMessageRepository;
    private final AgentSessionMessageFileRepository agentSessionMessageFileRepository;
    private final GitRepositoryRepository gitRepositoryRepository;

    private final AgentTokenEncryptor agentTokenEncryptor;

    private final FileStorage fileStorage;
    private final SsePublisher ssePublisher;

    /**
     * 문의 대화 실패 저장
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(Long questionId) {
        AgentSessionMessage question = question(questionId);
        AgentExecution execution = question.getAgentExecution();

        if (!AgentSessionService.ACTIVE.contains(execution.getStatus())) {
            return;
        }

        // 내부 예외나 인증정보는 사용자 이벤트에 노출하지 않는다.
        execution.fail("CHAT_FAILED", "AI 답변을 완료하지 못했습니다.");

        notifyUser(event(question, null));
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
    public Map<String, Object> complete(Long questionId, AgentResponse<String> result) {
        AgentSessionMessage question = question(questionId);
        AgentExecution execution = question.getAgentExecution();
        AgentSession session = question.getAgentSession();
        AgentSessionMessage answer = agentSessionMessageRepository.save(AgentSessionMessage.builder()
                .agentSession(session).agentExecution(execution).role("ASSISTANT").messageType(AgentSessionService.CHAT)
                .content(result.getData()).inputTokens(result.getInputTokens()).cachedInputTokens(result.getCachedInputTokens())
                .outputTokens(result.getOutputTokens()).build());
        session.connect(result.getSessionId(), LocalDateTime.now());
        execution.complete(result.getInputTokens(), result.getCachedInputTokens(), result.getOutputTokens());

        Map<String, Object> event = event(question, answer.getId());
        event.put("accountId", execution.getAgentAccount().getId());
        return event;
    }

    /**
     * 질문 조회
     */

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateQuestion(Long id) {
        AgentSession session = agentSessionMessageRepository.findById(id).orElseThrow(DataNotFoundException::new)
                .getAgentSession();

        session.connect(session.getExternalSessionId(), LocalDateTime.now());
    }

    /**
     * 대화 요청자에게 SSE 발송
     */
    public void notifyUser(Map<String, Object> event) {
        String loginId = (String) event.remove("loginId");
        Object answerId = event.get("answerMessageId");

        ssePublisher.publish(loginId, SseEventType.AGENT_CHAT_EXECUTION_FINISHED,
                answerId == null ? null : "/api/v1/agent-sessions/messages/" + answerId, event);
    }

    /**
     * 대화 완료 이벤트 데이터 구성
     */
    private Map<String, Object> event(AgentSessionMessage question, Long answerId) {
        AgentExecution execution = question.getAgentExecution();
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("loginId", execution.getUser().getLoginId());
        event.put("inquiryId", execution.getInquiryProcessor().getInquiry().getId().toString());
        event.put("sessionId", question.getAgentSession().getId().toString());
        event.put("executionId", execution.getId().toString());
        event.put("questionMessageId", question.getId().toString());
        event.put("answerMessageId", answerId == null ? null : answerId.toString());
        event.put("status", execution.getStatus());
        return event;
    }

    /**
     * 질문 조회
     */
    private AgentSessionMessage question(Long id) {
        return agentSessionMessageRepository.findById(id).orElseThrow(DataNotFoundException::new);
    }
}
