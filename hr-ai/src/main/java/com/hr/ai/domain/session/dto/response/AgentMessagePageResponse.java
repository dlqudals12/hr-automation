package com.hr.ai.domain.session.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.util.List;

@Getter
@RequiredArgsConstructor
@Schema(description = "시간순으로 표시할 AI 대화 메시지")
public class AgentMessagePageResponse {

    @Schema(description = "조회 구간 메시지")
    private final List<AgentMessageResponse> messages;

    @Schema(description = "이전 구간의 조회 기준 메시지 ID")
    private final String nextBeforeMessageId;

    @Schema(description = "이전 메시지 존재 여부")
    private final boolean hasMore;
}
