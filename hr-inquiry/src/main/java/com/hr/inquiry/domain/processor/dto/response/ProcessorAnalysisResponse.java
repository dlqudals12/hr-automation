package com.hr.inquiry.domain.processor.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import com.hr.core.data.model.entity.inquiry.ProcessorStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 선택한 차수의 분석 보고서와 AI 실행 상태를 반환한다.
 */
@Getter
@Schema(description = "문의 분석 보고서와 실행 상태 응답")
public class ProcessorAnalysisResponse {
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "작업 차수 ID")
    private final Long processorId;
    @Schema(description = "작업 차수 번호")
    private final int workNo;
    @Schema(description = "분석 진행 상태")
    private final ProcessorStatus status;
    @Schema(description = "선택한 차수의 최근 AI 실행 상태")
    private final String aiExecutionStatus;
    @Schema(description = "분석 보고서 작성 시각")
    private final LocalDateTime analyzedAt;
    @Schema(description = "분석 보고서 Markdown 본문")
    private final String reportContent;
    @Schema(description = "분석 요약")
    private final String summary;
    @Schema(description = "분석에서 확인하거나 추정한 원인")
    private final String cause;
    @Schema(description = "예상 작업 순서별 작업 유형")
    private final Map<Integer, String> taskTypes;
    @Schema(description = "작업 차수의 문의 분석 실패 사유")
    private final String analysisFailureReason;

    /**
     * 분석 상태 생성
     */
    private ProcessorAnalysisResponse(InquiryProcessor entity, String aiExecutionStatus, LocalDateTime analyzedAt,
                                      String reportContent, String summary, String cause, Map<Integer, String> taskTypes) {
        this.processorId = entity.getId();
        this.workNo = entity.getWorkNo();
        this.status = entity.getStatus();
        this.aiExecutionStatus = aiExecutionStatus;
        this.analyzedAt = analyzedAt;
        this.reportContent = reportContent;
        this.summary = summary;
        this.cause = cause;
        this.taskTypes = taskTypes;
        this.analysisFailureReason = entity.getAnalysisFailureReason();
    }

    /**
     * 분석 상태 응답 변환
     */
    public static ProcessorAnalysisResponse from(InquiryProcessor entity, String aiExecutionStatus,
                                                 LocalDateTime analyzedAt, String reportContent,
                                                 String summary, String cause, Map<Integer, String> taskTypes) {
        return new ProcessorAnalysisResponse(entity, aiExecutionStatus, analyzedAt, reportContent, summary, cause, taskTypes);
    }
}
