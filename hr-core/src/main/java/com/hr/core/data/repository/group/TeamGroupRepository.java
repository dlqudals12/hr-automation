package com.hr.core.data.repository.group;

import com.hr.core.data.model.entity.user.TeamGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * 팀 그룹 관리의 단건 저장·조회와 동적 검색을 제공한다.
 */
public interface TeamGroupRepository extends JpaRepository<TeamGroup, Long>, TeamGroupRepositoryCustom {
    boolean existsByTeam_IdAndGroupName(Long teamId, String groupName);
}
