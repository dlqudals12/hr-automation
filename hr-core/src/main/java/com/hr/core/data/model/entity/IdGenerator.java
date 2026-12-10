package com.hr.core.data.model.entity;

import java.security.SecureRandom;

/**
 * 단일 JVM에서 밀리초당 4096개 ID를 생성한다.
 */
public final class IdGenerator {
    private static final long EPOCH = 1_767_225_600_000L;

    private static final int NODE = new SecureRandom().nextInt(1024);

    private static long lastMillis;

    private static int sequence;

    private IdGenerator() { }

    /**
     * 시간 역행과 동일 밀리초 충돌을 방지한다.
     */
    public static synchronized long next() {
        long now = Math.max(System.currentTimeMillis(), lastMillis);
        if (now == lastMillis) {
            sequence = (sequence + 1) & 4095;
            if (sequence == 0) now = lastMillis + 1;
        } else {
            sequence = 0;
        }
        lastMillis = now;
        return ((now - EPOCH) << 22) | ((long) NODE << 12) | sequence;
    }
}
