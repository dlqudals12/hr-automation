package com.hr.auth.data.repository.user;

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
     * 조건이 지정된 사용자만 목록에 포함한다.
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
     * 로그인 ID를 입력한 경우에만 부분 검색한다.
     */
    private BooleanExpression loginIdContains(String loginId) {
        return loginId == null || loginId.isBlank() ? null : user.loginId.containsIgnoreCase(loginId);
    }

    /**
     * 사용자명을 입력한 경우에만 부분 검색한다.
     */
    private BooleanExpression userNameContains(String userName) {
        return userName == null || userName.isBlank() ? null : user.userName.containsIgnoreCase(userName);
    }

    /**
     * 팀이 지정되면 소속 사용자만 조회한다.
     */
    private BooleanExpression teamIdEq(Long teamId) {
        return teamId == null ? null : user.teamId.eq(teamId);
    }

    /**
     * 그룹이 지정되면 소속 사용자만 조회한다.
     */
    private BooleanExpression groupIdEq(Long groupId) {
        return groupId == null ? null : user.groupId.eq(groupId);
    }

    /**
     * 권한이 지정되면 해당 권한의 사용자만 조회한다.
     */
    private BooleanExpression roleTypeEq(Role roleType) {
        return roleType == null ? null : user.roleType.eq(roleType);
    }

    /**
     * 사용 여부가 지정되면 필터링한다.
     */
    private BooleanExpression useYnEq(Boolean useYn) {
        return useYn == null ? null : user.useYn.eq(useYn);
    }
}
