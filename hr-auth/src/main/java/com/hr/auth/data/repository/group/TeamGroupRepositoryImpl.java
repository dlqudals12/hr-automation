package com.hr.auth.data.repository.group;

import com.hr.core.data.model.entity.user.TeamGroup;
import com.hr.core.data.model.entity.user.QTeamGroup;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 팀 그룹 관리 목록을 전달받은 조건만 적용하여 검색한다.
 */
@Repository
@RequiredArgsConstructor
public class TeamGroupRepositoryImpl implements TeamGroupRepositoryCustom {

    private final QTeamGroup teamGroup = QTeamGroup.teamGroup;

    private final JPAQueryFactory jpaQueryFactory;

    /**
     * 입력된 검색 조건을 조합한다.
     */
    @Override
    public List<TeamGroup> search(Long teamId, String groupName, Boolean useYn) {
        return jpaQueryFactory
                .selectFrom(teamGroup)
                .where(teamIdEq(teamId), groupNameContains(groupName), useYnEq(useYn))
                .orderBy(teamGroup.id.desc())
                .fetch();
    }

    /**
     * 팀이 지정되면 소속 그룹만 조회한다.
     */
    private BooleanExpression teamIdEq(Long teamId) {
        return teamId == null ? null : teamGroup.teamId.eq(teamId);
    }

    /**
     * 그룹명이 입력되면 부분 검색한다.
     */
    private BooleanExpression groupNameContains(String groupName) {
        return groupName == null || groupName.isBlank() ? null : teamGroup.groupName.containsIgnoreCase(groupName);
    }

    /**
     * 사용 여부가 지정되면 필터링한다.
     */
    private BooleanExpression useYnEq(Boolean useYn) {
        return useYn == null ? null : teamGroup.useYn.eq(useYn);
    }
}
