package com.hr.customer.data.repository.setting;

import com.hr.core.data.model.entity.project.ProjectSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * 프로젝트별 설정값 관리의 단건 저장·조회와 동적 검색을 제공한다.
 */
public interface ProjectSettingRepository extends JpaRepository<ProjectSetting, Long>, ProjectSettingRepositoryCustom {
    boolean existsByProjectIdAndEnvironmentTypeAndSettingGroupCodeAndSettingCodeId(Long projectId, String environmentType, String settingGroupCode, Long settingCodeId);
    boolean existsBySettingCodeId(Long settingCodeId);
}
