package com.hr.ai.domain.session.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 다음 차수를 생성해 기존 문의 대화로 재분석을 요청한다.
 */
@Getter
@Schema(description = "다음 차수 재분석 요청")
public class AgentReanalysisRequest {

    @NotNull
    @Schema(description = "현재 작업 차수 ID")
    private Long processorId;

    @Size(max = 65535)
    @Schema(description = "기존 대화에 덧붙일 선택 질문")
    private String question;
}
