package com.hr.customer.data.repository.setting;

import com.hr.core.data.model.entity.project.SettingCode;
import java.util.List;

/**
 * 프로젝트 설정 항목 정의의 동적 검색 조건을 정의한다.
 */
public interface SettingCodeRepositoryCustom {

    List<SettingCode> search(String settingType, String settingCode, String settingName, Boolean useYn);
}
