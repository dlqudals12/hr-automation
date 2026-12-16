package com.hr.auth.global.sse;

import com.hr.auth.global.properties.SseProperties;
import com.hr.core.global.contract.SsePublisher;
import com.hr.core.global.sse.SseEventType;
import com.hr.core.global.sse.SseMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 로그인 ID별 SSE 연결을 하나씩 유지하고 커밋된 이벤트를 전달한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SseService implements SsePublisher {

    private final SseProperties sseProperties;
    private final ConcurrentHashMap<String, SseEmitter> connections = new ConcurrentHashMap<>();

    /**
     * 사용자 연결 등록
     */
    public SseEmitter connect(String loginId) {
        // 동일 사용자의 새 접속은 기존 연결을 교체한다.
        SseEmitter emitter = new SseEmitter(sseProperties.getTimeout().toMillis());
        SseEmitter previous = connections.put(loginId, emitter);

        // 이전 연결의 종료 콜백은 새 연결을 지우지 못하도록 한다.
        emitter.onCompletion(() -> connections.remove(loginId, emitter));
        emitter.onTimeout(() -> connections.remove(loginId, emitter));
        emitter.onError(error -> connections.remove(loginId, emitter));

        if (previous != null) {
            previous.complete();
        }

        // 연결 확인도 공통 이벤트 형식으로 전달한다.
        send(loginId, emitter, new SseMessage(SseEventType.CONNECTED, "", null));
        return emitter;
    }

    /**
     * 사용자 이벤트 발행
     */
    @Override
    public void publish(String loginId, SseEventType type, String uri, Object contents) {
        // 실패한 업무 트랜잭션의 이벤트는 전송하지 않는다.
        SseMessage message = new SseMessage(type, uri, contents);

        if (TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    deliver(loginId, message);
                }
            });
            return;
        }

        // 트랜잭션 밖에서 발행한 알림은 즉시 전달한다.
        deliver(loginId, message);
    }

    /**
     * 연결 유지 신호 전송
     */
    @Scheduled(fixedDelayString = "${hr.sse.heartbeat-interval:25000}")
    public void heartbeat() {
        // 주석 프레임은 화면 이벤트로 노출하지 않고 연결만 유지한다.
        connections.forEach((loginId, emitter) -> {
            try {
                emitter.send(SseEmitter.event().comment("heartbeat"));
            } catch (IOException | RuntimeException exception) {
                connections.remove(loginId, emitter);
                emitter.complete();
            }
        });
    }

    /**
     * 현재 연결 조회와 전달
     */
    private void deliver(String loginId, SseMessage message) {
        // 접속하지 않은 사용자에게 보낼 이벤트는 연결 저장소에 쌓지 않는다.
        SseEmitter emitter = connections.get(loginId);

        if (emitter != null) {
            send(loginId, emitter, message);
        }
    }

    /**
     * SSE 프레임 전송
     */
    private void send(String loginId, SseEmitter emitter, SseMessage message) {
        try {
            emitter.send(SseEmitter.event().data(message));
        } catch (IOException | RuntimeException exception) {
            // 끊어진 연결만 제거하고 업무 트랜잭션에는 전송 실패를 전파하지 않는다.
            connections.remove(loginId, emitter);
            emitter.complete();
            log.debug("SSE 연결 종료: loginId={}", loginId);
        }
    }
}
