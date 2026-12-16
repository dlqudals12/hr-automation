package com.hr.ai.event.agent;

/**
 * Agent 계정의 인증 상태 변경을 소유자에게 알리기 위한 이벤트다.
 */
public record AgentAccountAuthChangedEvent(String loginId, Long agentAccountId, String authStatus) {

}
