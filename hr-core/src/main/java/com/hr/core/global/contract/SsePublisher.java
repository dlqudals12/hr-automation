package com.hr.core.global.contract;

import com.hr.core.global.sse.SseEventType;

/**
 * 업무 모듈에서 로그인 사용자에게 실시간 이벤트를 보내는 계약이다.
 */
public interface SsePublisher {

    /**
     * 사용자 이벤트 발행
     */
    void publish(String loginId, SseEventType type, String uri, Object contents);
}
