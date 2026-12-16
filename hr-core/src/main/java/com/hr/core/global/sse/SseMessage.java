package com.hr.core.global.sse;

import lombok.Getter;

/**
 * 전체 화면에서 사용하는 실시간 이벤트 본문이다.
 */
@Getter
public class SseMessage {

    private final SseEventType type;
    private final String uri;
    private final Object contents;

    public SseMessage(SseEventType type, String uri, Object contents) {
        this.type = type;
        this.uri = uri;
        this.contents = contents;
    }
}
