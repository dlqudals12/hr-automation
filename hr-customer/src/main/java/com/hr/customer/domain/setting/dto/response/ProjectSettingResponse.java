package com.hr.customer.domain.setting.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.project.ProjectSetting;
import lombok.Getter;

/**
 * 프로젝트별 설정값 관리 조회 결과다.
 */
@Getter
@Schema(description = "프로젝트 설정값 응답")
public class ProjectSettingResponse {

    @Schema(description = "식별자. BIGINT를 문자열로 전달한다.")
    private final String id;
    @Schema(description = "프로젝트 식별자")
    private final String projectId;
    @Schema(description = "설정 항목 식별자")
    private final String settingCodeId;
    @Schema(description = "설정 적용 환경. COMMON, DEV 또는 PROD")
    private final String environmentType;
    @Schema(description = "설정 그룹 코드")
    private final String settingGroupCode;
    @Schema(description = "사용 여부")
    private final boolean useYn;
    @Schema(description = "프로젝트 설정값. 암호화 항목은 응답에서 마스킹한다.")
    private final String settingValue;

    private ProjectSettingResponse(ProjectSetting projectSetting, boolean encrypted) {
        this.id = projectSetting.getId().toString();
        this.projectId = projectSetting.getProjectId().toString();
        this.settingCodeId = projectSetting.getSettingCodeId().toString();
        this.environmentType = projectSetting.getEnvironmentType();
        this.settingGroupCode = projectSetting.getSettingGroupCode();
        this.useYn = projectSetting.isUseYn();
        this.settingValue = encrypted ? null : projectSetting.getSettingValue();
    }

    /**
     * Entity를 API 응답으로 변환한다.
     */
    public static ProjectSettingResponse from(ProjectSetting projectSetting, boolean encrypted) {
        return new ProjectSettingResponse(projectSetting, encrypted);
    }
}
