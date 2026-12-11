package com.hr.auth.data.repository.team;

import com.hr.core.data.model.entity.user.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * 팀 관리의 단건 저장·조회와 동적 검색을 제공한다.
 */
public interface TeamRepository extends JpaRepository<Team, Long>, TeamRepositoryCustom {
    Optional<Team> findByTeamName(String teamName);
}
