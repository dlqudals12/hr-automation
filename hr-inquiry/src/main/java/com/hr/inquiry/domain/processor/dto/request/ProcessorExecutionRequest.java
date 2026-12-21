package com.hr.inquiry.domain.processor.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 차수별 선택된 허용 조건과 추가 작업 지시를 저장한다.
 */
@Getter
@NoArgsConstructor
@Schema(description = "작업 실행 조건 저장 요청")
public class ProcessorExecutionRequest {
    @NotNull
    @Schema(description = "작업 차수 ID")
    private Long processorId;
    @NotNull
    @Schema(description = "선택한 허용 조건 코드만 전달")
    private List<String> conditions;
    @Schema(description = "추가 작업 지시")
    private String content;
    @Schema(description = "선택한 예상 작업 ID 목록, 생략하면 기존 선택 유지")
    private List<@NotNull Long> selectedTaskIds;
}
