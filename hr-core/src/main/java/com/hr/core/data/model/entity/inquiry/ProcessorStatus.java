package com.hr.core.data.model.entity.inquiry;

/**
 * 한 작업 차수의 분석과 실행 상태를 나타낸다.
 */
public enum ProcessorStatus {
    ANALYZING, READY, RUNNING, COMPLETED, FAILED
}
