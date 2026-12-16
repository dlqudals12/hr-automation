package com.hr.customer.domain.setting.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import lombok.Getter;

@Getter
@Schema(description = "설정 항목 수정 요청")
public class SettingCodeUpdateRequest {

    @NotNull
    @Schema(description = "수정 대상 ID")
    private Long id;

    @NotBlank
    @Size(max = 50)
    @Schema(description = "설정 유형")
    private String settingType;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "설정 항목 코드")
    private String settingCode;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "설정 항목명")
    private String settingName;

    @NotBlank
    @Size(max = 30)
    @Schema(description = "설정값 데이터 유형")
    private String valueType;

    @Schema(description = "기본 설정값. 암호화 항목에는 사용하지 않는다.")
    private String defaultValue;

    @Schema(description = "설정값 필수 여부")
    private boolean requiredYn;

    @Schema(description = "설정값 암호화 여부")
    private boolean encryptYn;

    @Size(max = 500)
    @Schema(description = "설명")
    private String description;

    @Schema(description = "목록 표시 순서")
    private int sortOrder;

}
