package com.hr.ai.domain.agentaccount.dto.response;

import com.hr.core.data.model.entity.agent.AgentAccount;
import com.hr.core.data.model.entity.agent.AgentAccountScope;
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

    @Schema(description = "계정 사용 범위. COMPANY 또는 PERSONAL")
    private final AgentAccountScope accountScope;

    @Schema(description = "로그인 사용자가 계정을 관리할 수 있는지 여부")
    private final boolean manageable;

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
    public static AgentAccountResponse from(AgentAccount agentAccount, Long userId) {
        // 공통 계정을 조회하는 사용자에게 소유자의 인증 이메일은 공개하지 않는다.
        boolean manageable = agentAccount.getUser().getId().equals(userId);

        return AgentAccountResponse.builder()
                .id(agentAccount.getId().toString())
                .agentType(agentAccount.getAgentType())
                .accountName(agentAccount.getAccountName())
                .accountScope(agentAccount.getAccountScope())
                .manageable(manageable)
                .accountEmail(manageable ? agentAccount.getAccountEmail() : null)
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
