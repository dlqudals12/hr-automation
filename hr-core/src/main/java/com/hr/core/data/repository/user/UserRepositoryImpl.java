package com.hr.core.data.repository.user;

import com.hr.core.data.model.entity.user.QUser;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 입력된 사용자 검색 조건을 QueryDSL로 조합한다.
 */
@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepositoryCustom {

    private final QUser user = QUser.user;

    private final JPAQueryFactory jpaQueryFactory;

    /**
     * 사용자 목록 검색
     */
    @Override
    public List<User> search(String loginId, String userName, Long teamId, Long groupId, Role roleType, Boolean useYn) {
        return jpaQueryFactory
                .selectFrom(user)
                .where(loginIdContains(loginId), userNameContains(userName), teamIdEq(teamId),
                        groupIdEq(groupId), roleTypeEq(roleType), useYnEq(useYn))
                .orderBy(user.id.desc())
                .fetch();
    }

    /**
     * 로그인 ID 포함 조건
     */
    private BooleanExpression loginIdContains(String loginId) {
        return loginId == null || loginId.isBlank() ? null : user.loginId.containsIgnoreCase(loginId);
    }

    /**
     * 사용자명 포함 조건
     */
    private BooleanExpression userNameContains(String userName) {
        return userName == null || userName.isBlank() ? null : user.userName.containsIgnoreCase(userName);
    }

    /**
     * 팀 ID 조건
     */
    private BooleanExpression teamIdEq(Long teamId) {
        return teamId == null ? null : user.team.id.eq(teamId);
    }

    /**
     * 그룹 ID 조건
     */
    private BooleanExpression groupIdEq(Long groupId) {
        return groupId == null ? null : user.teamGroup.id.eq(groupId);
    }

    /**
     * 역할 조건
     */
    private BooleanExpression roleTypeEq(Role roleType) {
        return roleType == null ? null : user.roleType.eq(roleType);
    }

    /**
     * 사용 여부 조건
     */
    private BooleanExpression useYnEq(Boolean useYn) {
        return useYn == null ? null : user.useYn.eq(useYn);
    }
}
