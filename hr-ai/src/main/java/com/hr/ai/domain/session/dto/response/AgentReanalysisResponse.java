package com.hr.ai.domain.session.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(description = "재분석용 다음 차수")
public class AgentReanalysisResponse {

    @Schema(description = "새 작업 차수 ID")
    private final String processorId;

    @Schema(description = "새 작업 차수 번호")
    private final Integer workNo;
}
