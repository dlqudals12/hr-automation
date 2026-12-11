package com.hr.customer.data.repository.manager;

import com.hr.core.data.model.entity.customer.CustomerManager;
import java.util.List;

/**
 * 고객사 담당자 관리의 동적 검색 조건을 정의한다.
 */
public interface CustomerManagerRepositoryCustom {

    List<CustomerManager> search(Long customerId, String managerName, String externalPid, Boolean useYn);
}
