package com.hr.customer.data.repository.project;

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
     * 입력된 검색 조건을 조합한다.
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
     * 고객사가 지정되면 해당 프로젝트만 조회한다.
     */
    private BooleanExpression customerIdEq(Long customerId) {
        return customerId == null ? null : project.customerId.eq(customerId);
    }

    /**
     * 프로젝트명이 입력되면 부분 검색한다.
     */
    private BooleanExpression projectNameContains(String projectName) {
        return projectName == null || projectName.isBlank()
                ? null : project.projectName.containsIgnoreCase(projectName);
    }

    /**
     * 프로젝트 코드가 입력되면 부분 검색한다.
     */
    private BooleanExpression projectCodeContains(String projectCode) {
        return projectCode == null || projectCode.isBlank()
                ? null : project.projectCode.containsIgnoreCase(projectCode);
    }

    /**
     * 내부 담당 그룹이 지정되면 필터링한다.
     */
    private BooleanExpression groupIdEq(Long groupId) {
        return groupId == null ? null : project.groupId.eq(groupId);
    }

    /**
     * 내부 주담당자가 지정되면 필터링한다.
     */
    private BooleanExpression userIdEq(Long userId) {
        return userId == null ? null : project.userId.eq(userId);
    }

    /**
     * 사용 여부가 지정되면 필터링한다.
     */
    private BooleanExpression useYnEq(Boolean useYn) {
        return useYn == null ? null : project.useYn.eq(useYn);
    }
}
