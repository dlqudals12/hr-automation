package com.hr.member.data.repository.team;

import com.hr.core.data.model.entity.member.Team;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 팀의 등록과 PK 기반 조회를 담당하는 저장소다.
 */
public interface TeamRepository extends JpaRepository<Team, Long> { }
