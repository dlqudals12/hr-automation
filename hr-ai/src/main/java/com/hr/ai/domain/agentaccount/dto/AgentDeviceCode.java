package com.hr.ai.domain.agentaccount.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

/**
 * 사용자 브라우저에서 입력할 Device Code 인증 정보를 전달한다.
 */
@Getter
@RequiredArgsConstructor
public class AgentDeviceCode {

    private final String verificationUri;
    private final String userCode;
    private final LocalDateTime expiresAt;
    
}
