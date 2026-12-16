package com.hr.ai.event.agent.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Agent 계정 인증 변경 알림에 노출할 최소 정보다.
 */
@Getter
@RequiredArgsConstructor
public class AgentAccountAuthChangedContents {

    private final String agentAccountId;
    private final String authStatus;
}
