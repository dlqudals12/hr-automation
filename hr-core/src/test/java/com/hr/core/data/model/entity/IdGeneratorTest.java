package com.hr.core.data.model.entity;

import org.junit.jupiter.api.Test;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IdGeneratorTest {
    /**
     * 병렬 요청에도 동일 JVM 내 PK가 중복되지 않는다.
     */
    @Test void uniqueAcrossConcurrentCalls() {
        Set<Long> ids = ConcurrentHashMap.newKeySet();
        IntStream.range(0, 20_000).parallel().forEach(i -> ids.add(IdGenerator.next()));
        assertEquals(20_000, ids.size());
    }
}
