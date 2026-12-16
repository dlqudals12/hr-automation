package com.hr.inquiry.domain.processor.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import com.hr.core.data.model.entity.inquiry.ProcessorStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 작업 실행 탭의 저장된 조건과 현재 상태를 반환한다.
 */
@Getter
@Builder
@Schema(description = "작업 실행 응답")
public class ProcessorExecutionResponse {
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "작업 차수 ID")
    private final Long processorId;
    @Schema(description = "차수 처리 상태")
    private final ProcessorStatus status;
    @Schema(description = "허용된 처리 조건 코드")
    private final List<String> conditions;
    @Schema(description = "추가 작업 지시")
    private final String content;
    @Schema(description = "작업 시작 일시")
    private final LocalDateTime startedAt;
    @Schema(description = "작업 종료 일시")
    private final LocalDateTime completedAt;
    @Schema(description = "예상 작업과 수행 상태")
    private final List<ProcessorTaskResponse> tasks;

    /**
     * 작업 실행 정보 응답 변환
     */
    public static ProcessorExecutionResponse from(InquiryProcessor entity, List<ProcessorTaskResponse> tasks,
                                                  List<String> conditions) {
        return ProcessorExecutionResponse.builder()
                .processorId(entity.getId())
                .status(entity.getStatus())
                .conditions(conditions)
                .content(entity.getContent())
                .startedAt(entity.getStartedAt())
                .completedAt(entity.getCompletedAt())
                .tasks(tasks)
                .build();
    }
}
