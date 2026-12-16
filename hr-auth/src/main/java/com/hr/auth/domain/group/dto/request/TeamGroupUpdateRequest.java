package com.hr.auth.domain.group.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import lombok.Getter;

@Getter
@Schema(description = "담당 그룹 수정 요청")
public class TeamGroupUpdateRequest {

    @NotNull
    @Schema(description = "수정 대상 ID")
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "담당 그룹명")
    private String groupName;

    @Size(max = 500)
    @Schema(description = "설명")
    private String description;

}
