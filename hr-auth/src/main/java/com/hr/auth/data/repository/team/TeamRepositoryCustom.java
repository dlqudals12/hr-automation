package com.hr.auth.data.repository.team;

import com.hr.core.data.model.entity.user.Team;
import java.util.List;

/**
 * 팀 관리의 동적 검색 조건을 정의한다.
 */
public interface TeamRepositoryCustom {

    List<Team> search(String teamName, Boolean useYn);
}
