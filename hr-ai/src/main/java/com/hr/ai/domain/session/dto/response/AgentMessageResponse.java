package com.hr.ai.domain.session.dto.response;

import com.hr.core.data.model.entity.agent.AgentExecution;
import com.hr.core.data.model.entity.agent.AgentSessionMessage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI 세션에 저장된 질문 또는 답변이다.
 */
@Getter
@Builder
@Schema(description = "AI 작업 세션 메시지")
public class AgentMessageResponse {
    @Schema(description = "메시지 ID")
    private final String messageId;
    @Schema(description = "세션 ID")
    private final String sessionId;
    @Schema(description = "질문과 답변을 연결하는 실행 ID")
    private final String executionId;
    @Schema(description = "메시지 역할")
    private final String role;
    @Schema(description = "메시지 유형")
    private final String messageType;
    @Schema(description = "본문")
    private final String content;
    @Schema(description = "요청자 이름")
    private final String requester;
    @Schema(description = "실행 계정 표시명")
    private final String accountName;
    @Schema(description = "실행에 실패한 경우 FAILED")
    private final String status;
    @Schema(description = "메시지 발생 시각")
    private final LocalDateTime createdAt;
    @Schema(description = "AI 실행 시작 일시")
    private final LocalDateTime startedAt;
    @Schema(description = "AI 실행 종료 일시")
    private final LocalDateTime completedAt;
    @Schema(description = "AI 실행 소요 시간(초)")
    private final Long durationSeconds;
    @Schema(description = "메시지 첨부 목록")
    private final List<AttachmentResponse> files;

    /**
     * 메시지와 실행 표시 정보 변환
     */
    public static AgentMessageResponse from(AgentSessionMessage message, List<AttachmentResponse> files) {
        // 작성자와 실행 계정을 분리해 대화 이력을 표시한다.
        AgentExecution execution = message.getAgentExecution();
        return AgentMessageResponse.builder()
                .messageId(message.getId().toString())
                .sessionId(message.getAgentSession().getId().toString())
                .executionId(execution == null ? null : execution.getId().toString())
                .requester(execution == null ? message.getCreatedBy() : execution.getUser().getUserName())
                .accountName(execution == null ? null : execution.getAgentAccount().getAccountName())
                .status(execution != null && "FAILED".equals(execution.getStatus()) ? "FAILED" : null)
                .role(message.getRole())
                .messageType(message.getMessageType())
                .content(message.getContent())
                .createdAt(message.getCreatedAt())
                .startedAt(message.getStartedAt())
                .completedAt(message.getCompletedAt())
                .durationSeconds(message.getDurationSeconds())
                .files(files)
                .build();
    }

    @Getter
    @Builder
    @Schema(description = "대화 첨부 표시 정보")
    public static class AttachmentResponse {
        @Schema(description = "파일 ID")
        private final String fileId;
        @Schema(description = "원본 파일명")
        private final String name;
    }
}
