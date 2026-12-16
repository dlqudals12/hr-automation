package com.hr.automation.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * AI 문의 등록 리스너 전용 스레드 풀을 등록한다.
 */
@Configuration
@EnableAsync
@RequiredArgsConstructor
public class InquiryExecutorConfig {

    private final InquiryExecutorProperties inquiryExecutorProperties;

    /**
     * 문의 등록 리스너 실행기 등록
     */
    @Bean("aiInquiryRegisteredListenerExecutor")
    public ThreadPoolTaskExecutor aiInquiryRegisteredListenerExecutor() {
        // 문의 등록 요청 스레드와 별도로 최초 분석 이벤트를 처리한다.
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // 이 리스너에 할당할 스레드 수와 대기열을 제한한다.
        executor.setCorePoolSize(inquiryExecutorProperties.getCoreSize());
        executor.setMaxPoolSize(inquiryExecutorProperties.getMaxSize());
        executor.setQueueCapacity(inquiryExecutorProperties.getQueueCapacity());
        executor.setThreadNamePrefix("ai-inquiry-registered-");

        // 이벤트 제출 시점의 인증 정보를 분석 작업 스레드에 전달한다.
        executor.setTaskDecorator(task -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            return () -> {
                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);

                try {
                    task.run();
                } finally {
                    // 풀 스레드가 다음 사용자의 인증 정보를 재사용하지 않게 한다.
                    SecurityContextHolder.clearContext();
                }
            };
        });

        // 종료 시 이미 접수한 이벤트를 마무리한다.
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.initialize();

        return executor;
    }
}
