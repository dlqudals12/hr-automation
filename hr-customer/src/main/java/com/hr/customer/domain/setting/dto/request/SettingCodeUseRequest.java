package com.hr.customer.domain.setting.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
@Schema(description = "설정 항목 사용 여부 변경 요청")
public class SettingCodeUseRequest {

    @NotNull
    @Schema(description = "수정 대상 ID")
    private Long id;

    @NotNull
    @Schema(description = "사용 여부")
    private Boolean useYn;
}
