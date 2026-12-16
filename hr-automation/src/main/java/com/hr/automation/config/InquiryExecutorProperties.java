package com.hr.automation.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * AI 문의 등록 리스너의 스레드 풀 크기를 관리한다.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "hr.ai.async.inquiry-registered-listener")
public class InquiryExecutorProperties {

    private int coreSize = 2;
    private int maxSize = 4;
    private int queueCapacity = 100;
}
