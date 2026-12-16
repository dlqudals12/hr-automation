package com.hr.core.data.repository.setting;

import com.hr.core.data.model.entity.project.ProjectSetting;
import com.hr.core.data.model.entity.project.QProjectSetting;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 프로젝트별 설정값 관리 목록을 전달받은 조건만 적용하여 검색한다.
 */
@Repository
@RequiredArgsConstructor
public class ProjectSettingRepositoryImpl implements ProjectSettingRepositoryCustom {

    private final JPAQueryFactory jpaQueryFactory;
    private final QProjectSetting projectSetting = QProjectSetting.projectSetting;

    /**
     * 프로젝트 설정 목록 검색
     */
    @Override
    public List<ProjectSetting> search(Long projectId, String environmentType, String settingGroupCode, Boolean useYn) {
        return jpaQueryFactory
                .selectFrom(projectSetting)
                .where(projectIdEq(projectId), environmentTypeEq(environmentType), settingGroupCodeContains(settingGroupCode), useYnEq(useYn))
                .orderBy(projectSetting.id.desc())
                .fetch();
    }

    /**
     * 프로젝트 ID 조건
     */
    private BooleanExpression projectIdEq(Long projectId) {
        // 프로젝트가 지정되지 않으면 전체 프로젝트를 조회한다.
        if (projectId == null) {
            return null;
        }

        return projectSetting.project.id.eq(projectId);
    }

    /**
     * 환경 유형 조건
     */
    private BooleanExpression environmentTypeEq(String environmentType) {
        // 환경이 지정되지 않으면 모든 환경을 조회한다.
        if (environmentType == null || environmentType.isBlank()) {
            return null;
        }

        return projectSetting.environmentType.eq(environmentType);
    }

    /**
     * 설정 그룹 코드 포함 조건
     */
    private BooleanExpression settingGroupCodeContains(String settingGroupCode) {
        // 검색어가 없으면 설정 그룹을 제한하지 않는다.
        if (settingGroupCode == null || settingGroupCode.isBlank()) {
            return null;
        }

        return projectSetting.settingGroupCode.containsIgnoreCase(settingGroupCode);
    }

    /**
     * 사용 여부 조건
     */
    private BooleanExpression useYnEq(Boolean useYn) {
        // 사용 여부가 없으면 활성·비활성 설정을 모두 조회한다.
        if (useYn == null) {
            return null;
        }

        return projectSetting.useYn.eq(useYn);
    }
}
