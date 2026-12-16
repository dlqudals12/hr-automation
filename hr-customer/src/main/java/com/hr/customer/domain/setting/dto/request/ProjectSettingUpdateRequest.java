package com.hr.customer.domain.setting.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import lombok.Getter;

@Getter
@Schema(description = "프로젝트 설정값 수정 요청")
public class ProjectSettingUpdateRequest {

    @NotNull
    @Schema(description = "수정 대상 ID")
    private Long id;

    @NotNull
    @Schema(description = "소속 프로젝트 ID")
    private Long projectId;

    @NotNull
    @Schema(description = "설정 항목 식별자")
    private Long settingCodeId;

    @NotBlank
    @Size(max = 30)
    @Schema(description = "설정 적용 환경. COMMON, DEV 또는 PROD")
    private String environmentType;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "설정 그룹 코드")
    private String settingGroupCode;

    @Schema(description = "프로젝트 설정값. 암호화 항목에서 생략하면 기존 값을 유지한다.")
    private String settingValue;

}
