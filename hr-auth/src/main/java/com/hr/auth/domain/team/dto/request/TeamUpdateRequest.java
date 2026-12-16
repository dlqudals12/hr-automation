package com.hr.auth.domain.team.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import lombok.Getter;

@Getter
@Schema(description = "팀 수정 요청")
public class TeamUpdateRequest {

    @NotNull
    @Schema(description = "수정 대상 ID")
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "팀명")
    private String teamName;

    @Size(max = 500)
    @Schema(description = "설명")
    private String description;

}
