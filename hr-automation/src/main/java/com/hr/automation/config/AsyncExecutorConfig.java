package com.hr.automation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.concurrent.DelegatingSecurityContextRunnable;

import java.util.concurrent.ScheduledThreadPoolExecutor;

/**
 * 최초 분석, 대화, 재분석이 사용하는 공통 AI 실행기를 설정한다.
 */
@Configuration
@EnableAsync
public class AsyncExecutorConfig {

    /**
     * 공통 AI 실행기 등록
     */
    @Bean
    public ThreadPoolTaskExecutor aiTaskExecutor(AiExecutorProperties properties) {
        // 모든 AI 작업이 같은 스레드 수와 대기열 한도를 사용한다.
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setVirtualThreads(true);
        executor.setCorePoolSize(properties.getCoreSize());
        executor.setMaxPoolSize(properties.getMaxSize());
        executor.setQueueCapacity(properties.getQueueCapacity());
        executor.setThreadNamePrefix("ai-task-");

        // 제출한 사용자의 인증을 작업 스레드에 전달하고 실행이 끝나면 복원한다.
        executor.setTaskDecorator(DelegatingSecurityContextRunnable::new);

        // 종료 시 접수된 작업을 마무리하게 한다.
        executor.setWaitForTasksToCompleteOnShutdown(true);
        return executor;
    }

    /**
     * Codex 프로세스 종료 시한 실행기 등록
     */
    @Bean(defaultCandidate = false, destroyMethod = "shutdownNow")
    public ScheduledThreadPoolExecutor codexTimeoutScheduler() {
        // 제한 시간을 넘긴 프로세스의 종료 작업만 예약한다.
        ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1,
                Thread.ofPlatform().daemon().name("codex-timeout-", 0).factory());
        scheduler.setRemoveOnCancelPolicy(true);
        return scheduler;
    }
}
