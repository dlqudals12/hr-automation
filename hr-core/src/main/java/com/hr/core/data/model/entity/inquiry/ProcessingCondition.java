package com.hr.core.data.model.entity.inquiry;

import java.util.Arrays;
import java.util.List;

/**
 * 문제 해결 실행에 허용할 수 있는 작업 범위 코드다.
 */
public enum ProcessingCondition {
    SOURCE("source"), ROUTINE("routine"), SCHEMA("schema"), DATA("data"),
    LOGS("logs"), TEST_DATA("testData"), VERIFY("verify");

    private final String code;

    ProcessingCondition(String code) {
        this.code = code;
    }

    /**
     * 처리 조건 코드 조회
     */
    public String code() {
        return code;
    }

    /**
     * 기본 처리 조건 조회
     */
    public static List<String> defaults() {
        return Arrays.stream(values()).map(ProcessingCondition::code).toList();
    }

    /**
     * 처리 조건 코드 확인
     */
    public static boolean contains(String code) {
        return Arrays.stream(values()).anyMatch(condition -> condition.code.equals(code));
    }
}
