package com.hr.core.data.model.entity.agent;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Agent 계정의 인증 진행 상태를 구분한다.
 */
@Getter
@RequiredArgsConstructor
public enum AgentAuthStatus {
    UNAUTHENTICATED("미인증"),
    AUTHENTICATING("인증 중"),
    AUTHENTICATED("인증 완료"),
    EXPIRED("인증 만료"),
    FAILED("인증 실패");

    private final String description;
}
