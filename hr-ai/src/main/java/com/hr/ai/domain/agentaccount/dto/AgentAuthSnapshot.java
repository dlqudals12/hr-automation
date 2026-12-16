package com.hr.ai.domain.agentaccount.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 계정 홈에서 확인한 인증 정보의 내부 전달값이다.
 */
@Getter
@Builder
public class AgentAuthSnapshot {

    private final String accountId;
    private final String email;
    private final String authType;
    private final String accessToken;
    private final LocalDateTime accessTokenAt;
    private final String refreshToken;
    private final LocalDateTime refreshTokenAt;

}
