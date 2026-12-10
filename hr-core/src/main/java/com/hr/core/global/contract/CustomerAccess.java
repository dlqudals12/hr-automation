package com.hr.core.global.contract;

import java.util.Set;

/**
 * 문의 모듈이 참조하는 고객사 권한 경계다.
 */
public interface CustomerAccess {
    Set<Long> customerIds(String loginId, String scope);
    boolean projectBelongsTo(Long projectId, Long customerId);
    boolean customerExists(Long customerId);
}
