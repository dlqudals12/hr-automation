package com.hr.customer.data.repository.group;

import com.hr.core.data.model.entity.customer.CustomerManager;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 고객사별 단일 주담당자와 회원별 담당 고객사 조회를 담당한다.
 */
public interface CustomerManagerRepository extends JpaRepository<CustomerManager, Long> {
    List<CustomerManager> findByUserId(Long userId);
    Optional<CustomerManager> findByCustomerId(Long customerId);
}
