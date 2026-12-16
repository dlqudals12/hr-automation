package com.hr.core.data.repository.team;

import com.hr.core.data.model.entity.user.Team;
import com.hr.core.data.model.entity.user.QTeam;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 팀 관리 목록을 전달받은 조건만 적용하여 검색한다.
 */
@Repository
@RequiredArgsConstructor
public class TeamRepositoryImpl implements TeamRepositoryCustom {

    private final QTeam team = QTeam.team;

    private final JPAQueryFactory jpaQueryFactory;

    /**
     * 팀 목록 검색
     */
    @Override
    public List<Team> search(String teamName, Boolean useYn) {
        return jpaQueryFactory
                .selectFrom(team)
                .where(teamNameContains(teamName), useYnEq(useYn))
                .orderBy(team.id.desc())
                .fetch();
    }

    /**
     * 팀명 포함 조건
     */
    private BooleanExpression teamNameContains(String teamName) {
        return teamName == null || teamName.isBlank() ? null : team.teamName.containsIgnoreCase(teamName);
    }

    /**
     * 사용 여부 조건
     */
    private BooleanExpression useYnEq(Boolean useYn) {
        return useYn == null ? null : team.useYn.eq(useYn);
    }
}
