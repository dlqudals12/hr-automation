package com.hr.ai.domain.agentaccount.dto.response;

import com.hr.core.data.model.entity.agent.AgentAccount;
import com.hr.core.data.model.entity.agent.AgentAuthStatus;
import com.hr.core.data.model.entity.agent.AgentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Builder;

import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 인증 비밀값과 서버 경로를 제외한 Agent 계정을 전달한다.
 */
@Getter
@Builder
@Schema(description = "Agent 계정 응답")
public class AgentAccountResponse {

    @Schema(description = "Agent 계정 ID")
    private final String id;

    @Schema(description = "Agent 유형")
    private final AgentType agentType;

    @Schema(description = "계정 표시명")
    private final String accountName;

    @Schema(description = "인증 계정 이메일")
    private final String accountEmail;

    @Schema(description = "인증 상태")
    private final AgentAuthStatus authStatus;

    @Schema(description = "인증 완료 일시")
    private final LocalDateTime authenticatedAt;

    @Schema(description = "기본 사용량 소진 비율")
    private final BigDecimal primaryUsedPercent;

    @Schema(description = "기본 사용량 다음 초기화 일시")
    private final LocalDateTime primaryResetAt;

    @Schema(description = "추가 사용량 소진 비율")
    private final BigDecimal secondaryUsedPercent;

    @Schema(description = "추가 사용량 다음 초기화 일시")
    private final LocalDateTime secondaryResetAt;

    @Schema(description = "마지막 사용량 조회 일시")
    private final LocalDateTime usageCheckedAt;

    @Schema(description = "사용 여부")
    private final Boolean useYn;

    /**
     * Entity 응답 변환
     */
    public static AgentAccountResponse from(AgentAccount agentAccount) {
        return AgentAccountResponse.builder()
                .id(agentAccount.getId().toString())
                .agentType(agentAccount.getAgentType())
                .accountName(agentAccount.getAccountName())
                .accountEmail(agentAccount.getAccountEmail())
                .authStatus(agentAccount.getAuthStatus())
                .authenticatedAt(agentAccount.getAuthenticatedAt())
                .primaryUsedPercent(agentAccount.getPrimaryUsedPercent())
                .primaryResetAt(agentAccount.getPrimaryResetAt())
                .secondaryUsedPercent(agentAccount.getSecondaryUsedPercent())
                .secondaryResetAt(agentAccount.getSecondaryResetAt())
                .usageCheckedAt(agentAccount.getUsageCheckedAt())
                .useYn(agentAccount.getUseYn())
                .build();
    }
}
