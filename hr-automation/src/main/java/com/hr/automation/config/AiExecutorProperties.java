package com.hr.automation.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 전체 AI 작업이 공유하는 스레드 풀의 용량을 설정한다.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "hr.ai.async")
public class AiExecutorProperties {

    private int coreSize;
    private int maxSize;
    private int queueCapacity;
}
