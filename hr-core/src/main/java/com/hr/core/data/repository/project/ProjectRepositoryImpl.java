package com.hr.core.data.repository.project;

import com.hr.core.data.model.entity.project.Project;
import com.hr.core.data.model.entity.project.QProject;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 프로젝트 관리 목록을 전달받은 조건만 적용하여 검색한다.
 */
@Repository
@RequiredArgsConstructor
public class ProjectRepositoryImpl implements ProjectRepositoryCustom {

    private final JPAQueryFactory jpaQueryFactory;
    private final QProject project = QProject.project;

    /**
     * 프로젝트 목록 검색
     */
    @Override
    public List<Project> search(Long customerId, String projectName, String projectCode, Long groupId, Long userId, Boolean useYn) {
        return jpaQueryFactory
                .selectFrom(project)
                .where(customerIdEq(customerId), projectNameContains(projectName), projectCodeContains(projectCode),
                        groupIdEq(groupId), userIdEq(userId), useYnEq(useYn))
                .orderBy(project.id.desc())
                .fetch();
    }

    /**
     * 고객사 ID 조건
     */
    private BooleanExpression customerIdEq(Long customerId) {
        return customerId == null ? null : project.customer.id.eq(customerId);
    }

    /**
     * 프로젝트명 포함 조건
     */
    private BooleanExpression projectNameContains(String projectName) {
        return projectName == null || projectName.isBlank()
                ? null : project.projectName.containsIgnoreCase(projectName);
    }

    /**
     * 프로젝트 코드 포함 조건
     */
    private BooleanExpression projectCodeContains(String projectCode) {
        return projectCode == null || projectCode.isBlank()
                ? null : project.projectCode.containsIgnoreCase(projectCode);
    }

    /**
     * 그룹 ID 조건
     */
    private BooleanExpression groupIdEq(Long groupId) {
        return groupId == null ? null : project.teamGroup.id.eq(groupId);
    }

    /**
     * 사용자 ID 조건
     */
    private BooleanExpression userIdEq(Long userId) {
        return userId == null ? null : project.user.id.eq(userId);
    }

    /**
     * 사용 여부 조건
     */
    private BooleanExpression useYnEq(Boolean useYn) {
        return useYn == null ? null : project.useYn.eq(useYn);
    }
}
