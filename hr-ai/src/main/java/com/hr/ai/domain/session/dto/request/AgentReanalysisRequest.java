package com.hr.ai.domain.session.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 선택한 작업 차수를 기존 대화로 재분석한다.
 */
@Getter
@Schema(description = "현재 차수 재분석 요청")
public class AgentReanalysisRequest {

    @NotNull
    @Schema(description = "현재 작업 차수 ID")
    private Long processorId;

    @Size(max = 65535)
    @Schema(description = "재분석에 반영할 추가 작업 지시 (선택)")
    private String additionalInstructions;
}
