package com.hr.inquiry.domain.processor.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.hr.core.data.model.entity.inquiry.InquiryProcessorTask;
import com.hr.core.data.model.entity.inquiry.ProcessorTaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 차수별 예상 작업과 실제 수행 상태를 표시한다.
 */
@Getter
@Builder
@Schema(description = "작업 항목 응답")
public class ProcessorTaskResponse {
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "작업 ID")
    private final Long taskId;
    @Schema(description = "작업 내용")
    private final String content;
    @Schema(description = "선택 여부")
    private final boolean selectedYn;
    @Schema(description = "수행 상태")
    private final ProcessorTaskStatus status;
    @Schema(description = "표시 순서")
    private final int sortOrder;
    @Schema(description = "시작 일시")
    private final LocalDateTime startedAt;
    @Schema(description = "종료 일시")
    private final LocalDateTime completedAt;

    /**
     * 개별 작업 응답 변환
     */
    public static ProcessorTaskResponse from(InquiryProcessorTask entity) {
        return ProcessorTaskResponse.builder()
                .taskId(entity.getId())
                .content(entity.getContent())
                .selectedYn(entity.getSelectedYn())
                .status(entity.getStatus())
                .sortOrder(entity.getSortOrder())
                .startedAt(entity.getStartedAt())
                .completedAt(entity.getCompletedAt())
                .build();
    }
}
