package com.hr.customer.data.repository.setting;

import com.hr.core.data.model.entity.project.ProjectSetting;
import java.util.List;

/**
 * 프로젝트별 설정값 관리의 동적 검색 조건을 정의한다.
 */
public interface ProjectSettingRepositoryCustom {

    List<ProjectSetting> search(Long projectId, String environmentType, String settingGroupCode, Boolean useYn);
}
