package com.hr.inquiry.domain.processor.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import com.hr.core.data.model.entity.inquiry.ProcessorStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 선택한 차수의 분석 진행 상태를 반환한다.
 */
@Getter
@Schema(description = "문의 분석 상태 응답")
public class ProcessorAnalysisResponse {
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "작업 차수 ID")
    private final Long processorId;
    @Schema(description = "작업 차수 번호")
    private final int workNo;
    @Schema(description = "분석 진행 상태")
    private final ProcessorStatus status;

    /**
     * 분석 상태 생성
     */
    private ProcessorAnalysisResponse(InquiryProcessor entity) {
        this.processorId = entity.getId();
        this.workNo = entity.getWorkNo();
        this.status = entity.getStatus();
    }

    /**
     * 분석 상태 응답 변환
     */
    public static ProcessorAnalysisResponse from(InquiryProcessor entity) {
        return new ProcessorAnalysisResponse(entity);
    }
}
