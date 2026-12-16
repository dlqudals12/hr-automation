package com.hr.inquiry.domain.processor.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import com.hr.core.data.model.entity.inquiry.ProcessorStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 문의의 작업 차수 선택 목록을 구성한다.
 */
@Getter
@Schema(description = "작업 차수 응답")
public class ProcessorWorkResponse {
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "작업 차수 ID")
    private final Long processorId;
    @Schema(description = "작업 차수 번호")
    private final int workNo;
    @Schema(description = "차수 처리 상태")
    private final ProcessorStatus status;

    /**
     * 작업 차수 생성
     */
    private ProcessorWorkResponse(InquiryProcessor entity) {
        this.processorId = entity.getId();
        this.workNo = entity.getWorkNo();
        this.status = entity.getStatus();
    }

    /**
     * 작업 차수 응답 변환
     */
    public static ProcessorWorkResponse from(InquiryProcessor entity) {
        return new ProcessorWorkResponse(entity);
    }
}
