package com.hr.customer.data.repository.setting;

import com.hr.core.data.model.entity.project.SettingCode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * 프로젝트 설정 항목 정의의 단건 저장·조회와 동적 검색을 제공한다.
 */
public interface SettingCodeRepository extends JpaRepository<SettingCode, Long>, SettingCodeRepositoryCustom {
    boolean existsBySettingTypeAndSettingCode(String settingType, String settingCode);
}
