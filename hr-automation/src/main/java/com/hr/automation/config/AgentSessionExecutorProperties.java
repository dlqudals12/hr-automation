package com.hr.automation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * 대화와 재분석 실행기의 스레드와 대기열 한도를 설정한다.
 */
@ConfigurationProperties("hr.ai.async.agent-session")
public record AgentSessionExecutorProperties(@DefaultValue("2") int coreSize,
                                             @DefaultValue("4") int maxSize,
                                             @DefaultValue("50") int queueCapacity) {
}
