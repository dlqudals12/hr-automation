package com.hr.customer.data.repository.manager;

import com.hr.core.data.model.entity.customer.CustomerManager;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * 고객사 담당자 관리의 단건 저장·조회와 동적 검색을 제공한다.
 */
public interface CustomerManagerRepository extends JpaRepository<CustomerManager, Long>, CustomerManagerRepositoryCustom {
    boolean existsByExternalPid(String externalPid);
}
