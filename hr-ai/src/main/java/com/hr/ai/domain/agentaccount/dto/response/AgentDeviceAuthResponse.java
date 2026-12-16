package com.hr.ai.domain.agentaccount.dto.response;

import com.hr.ai.domain.agentaccount.dto.AgentDeviceCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 사용자의 브라우저에서 진행할 인증 코드만 전달한다.
 */
@Getter
@Schema(description = "Codex Device Code 인증 응답")
public class AgentDeviceAuthResponse {

    @Schema(description = "사용자 PC에서 열 인증 URL")
    private final String verificationUri;

    @Schema(description = "15분 유효한 일회용 코드")
    private final String userCode;

    @Schema(description = "일회용 코드 만료 일시")
    private final LocalDateTime expiresAt;

    /**
     * Device Code 응답 생성
     */
    private AgentDeviceAuthResponse(AgentDeviceCode deviceCode) {
        this.verificationUri = deviceCode.getVerificationUri();
        this.userCode = deviceCode.getUserCode();
        this.expiresAt = deviceCode.getExpiresAt();
    }

    /**
     * Device Code 응답 변환
     */
    public static AgentDeviceAuthResponse from(AgentDeviceCode deviceCode) {
        return new AgentDeviceAuthResponse(deviceCode);
    }
}
