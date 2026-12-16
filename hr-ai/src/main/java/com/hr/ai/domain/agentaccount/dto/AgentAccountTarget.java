package com.hr.ai.domain.agentaccount.dto;

import com.hr.core.data.model.entity.agent.AgentAuthStatus;
import com.hr.core.data.model.entity.agent.AgentType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 인증 처리에 필요한 계정 소유 범위와 홈 경로를 전달한다.
 */
@Getter
@Builder
public class AgentAccountTarget {

    private final Long id;
    private final AgentType agentType;
    private final String accountPath;
    private final AgentAuthStatus authStatus;
    private final LocalDateTime authCheckedAt;

}
