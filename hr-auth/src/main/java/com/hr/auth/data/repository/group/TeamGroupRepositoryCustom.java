package com.hr.auth.data.repository.group;

import com.hr.core.data.model.entity.user.TeamGroup;
import java.util.List;

/**
 * 팀 그룹 관리의 동적 검색 조건을 정의한다.
 */
public interface TeamGroupRepositoryCustom {

    List<TeamGroup> search(Long teamId, String groupName, Boolean useYn);
}
