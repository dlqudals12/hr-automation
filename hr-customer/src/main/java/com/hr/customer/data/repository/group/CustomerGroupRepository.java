package com.hr.customer.data.repository.group;

import com.hr.core.data.model.entity.customer.CustomerGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 팀별 고객사 담당 그룹을 조회하고 저장한다.
 */
public interface CustomerGroupRepository extends JpaRepository<CustomerGroup, Long> {
    List<CustomerGroup> findByTeamId(Long teamId);
}
