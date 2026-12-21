package com.hr.ai.domain.session.service;

import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.processor.AgentProcessorRegistry;
import com.hr.ai.domain.agentaccount.service.AgentAccountService;
import com.hr.ai.domain.analysis.dto.InquiryAnalysisRequest;
import com.hr.core.data.repository.agent.AgentSessionMessageFileRepository;
import com.hr.core.data.repository.agent.AgentSessionMessageRepository;
import com.hr.core.data.repository.project.GitRepositoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 저장된 질문 실행, 최종 답변 저장과 커밋 후 SSE 전송을 담당한다.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AgentChatWorker {

    private final AgentSessionMessageRepository agentSessionMessageRepository;
    private final AgentSessionMessageFileRepository agentSessionMessageFileRepository;
    private final GitRepositoryRepository gitRepositoryRepository;

    private final AgentSessionPersistenceService agentSessionPersistenceService;

    private final AgentProcessorRegistry agentProcessorRegistry;
    private final AgentAccountService agentAccountService;


    /**
     * 접수된 문의 질문 실행
     */
    public void run(Long questionId) {
        try {
            // 호출 입력과 실행 상태를 저장한 뒤 DB 트랜잭션 밖에서 Codex를 실행한다.
            InquiryAnalysisRequest request = agentSessionPersistenceService.begin(questionId);

            if (request == null) {
                return;
            }

            AgentResponse<String> result = agentProcessorRegistry
                    .processor(request.getAgentType())
                    .chat(request, sessionId ->
                            // 외부 세션을 연 즉시 ID를 커밋해 답변 실패 후에도 같은 세션으로 재개한다.
                            agentSessionPersistenceService.updateQuestion(questionId)
                    );

            // 답변과 실행 완료 상태를 한 번에 저장한다.
            Map<String, Object> event = agentSessionPersistenceService.complete(questionId, result);

            if (result.getAccountUsage() != null) {
                try {
                    assert event != null;

                    agentAccountService.recordUsage((Long) event.remove("accountId"), result.getAccountUsage());
                } catch (RuntimeException exception) {
                    log.warn("대화 실행 계정 사용량 저장 실패: questionId={}", questionId, exception);
                }
            }

            assert event != null;

            event.remove("accountId");
            agentSessionPersistenceService.notifyUser(event);
        } catch (RuntimeException exception) {
            log.error("문의 대화 실행 실패: questionId={}", questionId, exception);
            agentSessionPersistenceService.fail(questionId);
        }
    }


}
