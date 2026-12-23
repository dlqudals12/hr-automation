package com.hr.ai.domain.session.service;

import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.processor.AgentProcessorRegistry;
import com.hr.ai.domain.agentaccount.service.AgentAccountService;
import com.hr.ai.domain.analysis.dto.InquiryAnalysisRequest;
import com.hr.ai.domain.session.dto.AgentChatCompletion;
import com.hr.core.global.contract.SsePublisher;
import com.hr.core.global.sse.SseEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 저장된 질문 실행, 최종 답변 저장과 커밋 후 SSE 전송을 담당한다.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AgentChatWorker {

    private final AgentSessionPersistenceService agentSessionPersistenceService;
    private final AgentProcessorRegistry agentProcessorRegistry;
    private final AgentAccountService agentAccountService;
    private final SsePublisher ssePublisher;

    /**
     * 접수된 문의 질문 실행
     */
    public void run(Long questionId) {
        AgentResponse<String> result;
        AgentChatCompletion completion;

        try {
            // 호출 입력과 실행 상태를 저장한 뒤 DB 트랜잭션 밖에서 Codex를 실행한다.
            InquiryAnalysisRequest request = agentSessionPersistenceService.begin(questionId);

            if (request == null) {
                return;
            }

            // 실제 Codex가 연 세션 ID를 받아 다음 대화의 재개에 사용한다.
            result = agentProcessorRegistry
                    .processor(request.getAgentType())
                    .chat(request, sessionId -> agentSessionPersistenceService.connectExternalSession(questionId, sessionId));

            // 저장 서비스가 커밋된 뒤에만 통지할 정보를 사용한다.
            completion = agentSessionPersistenceService.complete(questionId, result);
        } catch (RuntimeException exception) {
            log.error("문의 대화 실행 실패: questionId={}", questionId, exception);
            fail(questionId);
            return;
        }

        // 계정 사용량 저장 실패와 답변 저장 결과를 구분한다.
        if (result.getAccountUsage() != null) {
            try {
                agentAccountService.recordUsage(completion.getAccountId(), result.getAccountUsage());
            } catch (RuntimeException exception) {
                log.warn("대화 실행 계정 사용량 저장 실패: questionId={}", questionId, exception);
            }
        }

        notifyUser(completion);
    }

    /**
     * 문의 대화 실패 처리
     */
    public void fail(Long questionId) {
        // 실패 상태를 커밋한 뒤 대기 화면에 알린다.
        AgentChatCompletion completion = agentSessionPersistenceService.fail(questionId);

        if (completion != null) {
            notifyUser(completion);
        }
    }

    /**
     * 대화 요청자에게 SSE 발송
     */
    private void notifyUser(AgentChatCompletion completion) {
        // 내부 계정 ID와 수신자 정보는 SSE 본문에 싣지 않는다.
        AgentChatCompletion.Contents contents = completion.getContents();
        String answerId = contents.getAnswerMessageId();
        String uri = answerId == null ? null : "/api/v1/agent-sessions/messages/" + answerId;
        ssePublisher.publish(completion.getLoginId(), SseEventType.AGENT_CHAT_EXECUTION_FINISHED, uri, contents);
    }
}
