package com.hr.core.data.model.entity.agent;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 연동 가능한 Agent 종류를 구분한다.
 */
@Getter
@RequiredArgsConstructor
public enum AgentType {
    CODEX("Codex"),
    CLAUDE_CODE("Claude Code");

    private final String description;
}
