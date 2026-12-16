package com.hr.ai.domain.agentaccount.dto.response;

import lombok.*;

@NoArgsConstructor
@Builder
@Getter
@Setter
@AllArgsConstructor
public class AgentResponse<T> {

    private String sessionId;
    private T data;

    private Long inputTokens;
    private Long cachedInputTokens;
    private Long outputTokens;
}
