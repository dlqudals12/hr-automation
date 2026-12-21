package com.hr.automation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.concurrent.DelegatingSecurityContextRunnable;

/**
 * 대화와 재분석 리스너 전용 실행기를 등록한다.
 */
@Configuration
public class AgentSessionExecutorConfig {

    /**
     * 세션 요청 리스너 실행기 등록
     */
    @Bean("agentSessionRequestedListenerExecutor")
    public ThreadPoolTaskExecutor agentSessionRequestedListenerExecutor(AgentSessionExecutorProperties properties) {
        // 비동기 실행 요청의 수와 대기열을 제한한다.
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(properties.coreSize());
        executor.setMaxPoolSize(properties.maxSize());
        executor.setQueueCapacity(properties.queueCapacity());
        executor.setThreadNamePrefix("agent-session-");
        executor.setTaskDecorator(DelegatingSecurityContextRunnable::new);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        return executor;
    }
}
