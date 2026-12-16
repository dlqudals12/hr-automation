package com.hr.core.data.model.entity.project;

/**
 * Git 저장소의 로컬 복제 상태.
 */
public enum GitSyncStatus {
    NOT_CLONED,
    CLONING,
    CLONED,
    FAILED
}
