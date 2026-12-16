package com.hr.ai.domain.agentaccount.dto;

import lombok.Getter;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Codex 사용량 창과 다음 초기화 시각을 전달한다.
 */
@Getter
@Builder
public class AgentUsageSnapshot {

    private final BigDecimal primaryUsedPercent;
    private final LocalDateTime primaryResetAt;
    private final BigDecimal secondaryUsedPercent;
    private final LocalDateTime secondaryResetAt;
    private final LocalDateTime checkedAt;
}
