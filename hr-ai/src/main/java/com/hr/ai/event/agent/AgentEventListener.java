package com.hr.ai.event.agent;

import com.hr.ai.event.agent.dto.AgentAccountAuthChangedContents;
import com.hr.core.global.contract.SsePublisher;
import com.hr.core.global.sse.SseEventType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Agent 업무 이벤트를 커밋 후 소유자 SSE 연결로 전달한다.
 */
@Component
@RequiredArgsConstructor
public class AgentEventListener {

    private final SsePublisher ssePublisher;

    /**
     * Agent 인증 상태 변경 전달
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAuthChanged(AgentAccountAuthChangedEvent event) {
        // 수신한 브라우저가 REST로 다시 조회하도록 계정 ID와 상태만 보낸다.
        AgentAccountAuthChangedContents contents = new AgentAccountAuthChangedContents(
                event.agentAccountId().toString(), event.authStatus());

        // 공통 발행자가 업무 트랜잭션 커밋 뒤 소유자 연결에만 전달한다.
        ssePublisher.publish(event.loginId(), SseEventType.AGENT_ACCOUNT_AUTH_CHANGED, "", contents);
    }
}
