package com.hr.ai.event;

/**
 * 저장된 문의 대화를 비동기 실행하도록 전달한다.
 */
public record AgentChatRequestedEvent(Long questionMessageId) {
}
