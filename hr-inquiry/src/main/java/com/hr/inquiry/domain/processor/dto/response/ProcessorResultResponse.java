package com.hr.inquiry.domain.processor.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import com.hr.core.data.model.entity.inquiry.ProcessorStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 선택한 차수에 저장된 실제 처리 결과를 반환한다.
 */
@Getter
@Schema(description = "작업 처리 결과 응답")
public class ProcessorResultResponse {
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "작업 차수 ID")
    private final Long processorId;
    @Schema(description = "차수 처리 상태")
    private final ProcessorStatus status;
    @Schema(description = "실제 수행 결과")
    private final String resultContent;
    @Schema(description = "시작 일시")
    private final LocalDateTime startedAt;
    @Schema(description = "종료 일시")
    private final LocalDateTime completedAt;

    /**
     * 처리 결과 생성
     */
    private ProcessorResultResponse(InquiryProcessor entity) {
        this.processorId = entity.getId();
        this.status = entity.getStatus();
        this.resultContent = entity.getResultContent();
        this.startedAt = entity.getStartedAt();
        this.completedAt = entity.getCompletedAt();
    }

    /**
     * 처리 결과 응답 변환
     */
    public static ProcessorResultResponse from(InquiryProcessor entity) {
        return new ProcessorResultResponse(entity);
    }
}
