package com.hr.ai.domain.session.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@Schema(description = "문의 AI 작업 세션")
public class AgentSessionResponse {
    @Schema(description = "고정 작업 세션 ID")
    private final String sessionId;
    @Schema(description = "세션 Agent 유형")
    private final String agentType;
    @Schema(description = "현재 실행 계정 표시명")
    private final String accountName;
    @Schema(description = "기본 사용률")
    private final BigDecimal primaryUsedPercent;
    @Schema(description = "기본 한도 초기화 시각")
    private final LocalDateTime primaryResetAt;
    @Schema(description = "추가 사용률")
    private final BigDecimal secondaryUsedPercent;
    @Schema(description = "추가 한도 초기화 시각")
    private final LocalDateTime secondaryResetAt;
    @Schema(description = "새 메시지 전송 가능 여부")
    private final boolean canSend;
}
