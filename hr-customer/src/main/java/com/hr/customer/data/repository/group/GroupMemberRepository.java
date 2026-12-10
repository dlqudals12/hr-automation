package com.hr.customer.data.repository.group;

import com.hr.core.data.model.entity.customer.GroupMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 그룹의 회원 배정과 회원별 소속 그룹 조회를 담당한다.
 */
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    List<GroupMember> findByUserId(Long userId);
    boolean existsByGroupIdAndUserId(Long groupId, Long userId);
}
