package com.hr.ai.cli.codex;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.ai.global.properties.AgentAccountProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CodexCliDeadlineTest {

    private final ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
    private final CodexCli codexCli = new CodexCli(mock(AgentAccountProperties.class), new ObjectMapper(), scheduler);

    @AfterEach
    void stopScheduler() {
        scheduler.shutdownNow();
    }

    @Test
    void deadlineTerminatesProcessTreeAndUnblocksTheExchange() throws Exception {
        Process process = mock(Process.class);
        ProcessHandle child = mock(ProcessHandle.class);
        CountDownLatch pipeClosed = new CountDownLatch(1);
        Thread caller = Thread.currentThread();
        when(process.descendants()).thenReturn(Stream.of(child));
        when(process.destroyForcibly()).thenAnswer(invocation -> {
            pipeClosed.countDown();
            return process;
        });

        Callable<String> exchange = () -> {
            // 입출력은 호출 스레드에서 실행되고 종료 시한이 파이프 읽기를 해제한다.
            assertThat(Thread.currentThread()).isSameAs(caller);
            assertThat(pipeClosed.await(3, TimeUnit.SECONDS)).isTrue();
            throw new IOException("pipe closed");
        };

        Method method = CodexCli.class.getDeclaredMethod("exchangeWithDeadline", Process.class, long.class,
                Callable.class);
        method.setAccessible(true);
        assertThatThrownBy(() -> method.invoke(codexCli, process, 0L, exchange))
                .isInstanceOf(InvocationTargetException.class)
                .hasCauseInstanceOf(TimeoutException.class);
        verify(child).destroyForcibly();
        verify(process).destroyForcibly();
    }
}
