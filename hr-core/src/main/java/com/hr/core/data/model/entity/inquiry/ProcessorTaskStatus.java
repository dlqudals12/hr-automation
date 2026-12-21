package com.hr.core.data.model.entity.inquiry;

/**
 * 개별 작업의 실행 상태를 나타낸다.
 */
public enum ProcessorTaskStatus {
    PENDING, RUNNING, COMPLETED, FAILED, SKIPPED, EXCLUDED_BY_CONDITION
}
