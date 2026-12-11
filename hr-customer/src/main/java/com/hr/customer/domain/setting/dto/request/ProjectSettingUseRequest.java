package com.hr.customer.domain.setting.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
@Schema(description = "프로젝트 설정값 사용 여부 변경 요청")
public class ProjectSettingUseRequest {

    @NotNull
    @Schema(description = "사용 여부")
    private Boolean useYn;
}
