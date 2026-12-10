package com.hr.customer.data.repository.group;

import com.hr.core.data.model.entity.customer.GroupCustomer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 그룹별 담당 고객사 조회와 중복 배정 확인을 담당한다.
 */
public interface GroupCustomerRepository extends JpaRepository<GroupCustomer, Long> {
    List<GroupCustomer> findByGroupIdIn(Iterable<Long> groupIds);
    boolean existsByGroupIdAndCustomerId(Long groupId, Long customerId);
}
