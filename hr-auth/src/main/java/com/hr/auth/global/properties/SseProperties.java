package com.hr.auth.global.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * SSE 연결 만료와 유지 신호 주기를 관리한다.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "hr.sse")
public class SseProperties {

    private Duration timeout = Duration.ofMinutes(30);
    private Duration heartbeatInterval = Duration.ofSeconds(25);
}
