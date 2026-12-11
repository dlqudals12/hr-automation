package com.hr.customer.domain.setting.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.project.SettingCode;
import lombok.Getter;

/**
 * 프로젝트 설정 항목 정의 조회 결과다.
 */
@Getter
@Schema(description = "설정 항목 응답")
public class SettingCodeResponse {

    @Schema(description = "식별자. BIGINT를 문자열로 전달한다.")
    private final String id;
    @Schema(description = "설정 유형")
    private final String settingType;
    @Schema(description = "설정 항목 코드")
    private final String settingCode;
    @Schema(description = "설정 항목명")
    private final String settingName;
    @Schema(description = "설정값 데이터 유형")
    private final String valueType;
    @Schema(description = "기본 설정값. 암호화 항목에는 사용하지 않는다.")
    private final String defaultValue;
    @Schema(description = "설정값 필수 여부")
    private final boolean requiredYn;
    @Schema(description = "설정값 암호화 여부")
    private final boolean encryptYn;
    @Schema(description = "설명")
    private final String description;
    @Schema(description = "목록 표시 순서")
    private final int sortOrder;
    @Schema(description = "사용 여부")
    private final boolean useYn;

    private SettingCodeResponse(SettingCode settingCode) {
        this.id = settingCode.getId().toString();
        this.settingType = settingCode.getSettingType();
        this.settingCode = settingCode.getSettingCode();
        this.settingName = settingCode.getSettingName();
        this.valueType = settingCode.getValueType();
        this.defaultValue = settingCode.getDefaultValue();
        this.requiredYn = settingCode.isRequiredYn();
        this.encryptYn = settingCode.isEncryptYn();
        this.description = settingCode.getDescription();
        this.sortOrder = settingCode.getSortOrder();
        this.useYn = settingCode.isUseYn();
    }

    /**
     * Entity를 API 응답으로 변환한다.
     */
    public static SettingCodeResponse from(SettingCode settingCode) {
        return new SettingCodeResponse(settingCode);
    }
}
