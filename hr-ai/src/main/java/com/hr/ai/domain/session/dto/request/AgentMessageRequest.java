package com.hr.ai.domain.session.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 고정 문의 세션에 보낼 질문이다.
 */
@Getter
@Schema(description = "AI 작업 세션 질문 전송")
public class AgentMessageRequest {

    @NotNull
    @Schema(description = "문의 ID")
    private Long inquiryId;

    @Size(max = 65535)
    @Schema(description = "질문 본문. 첨부가 있으면 생략 가능")
    private String content;
}
