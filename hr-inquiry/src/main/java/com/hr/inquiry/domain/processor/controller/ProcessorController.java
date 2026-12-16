package com.hr.inquiry.domain.processor.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.inquiry.domain.processor.dto.request.ProcessorExecutionRequest;
import com.hr.inquiry.domain.processor.dto.response.ProcessorAnalysisResponse;
import com.hr.inquiry.domain.processor.dto.response.ProcessorExecutionResponse;
import com.hr.inquiry.domain.processor.dto.response.ProcessorResultResponse;
import com.hr.inquiry.domain.processor.dto.response.ProcessorWorkResponse;
import com.hr.inquiry.domain.processor.service.ProcessorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 문의 상세 탭에서 공통으로 선택하는 작업 차수와 저장된 내용을 제공한다.
 */
@Tag(name = "문의 작업 차수")
@RestController
@RequestMapping("/api/v1/processors")
@RequiredArgsConstructor
public class ProcessorController {
    private final ProcessorService processorService;

    /**
     * 작업 차수 목록 조회
     */
    @Operation(summary = "문의 작업 차수 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = ProcessorWorkResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/work-no")
    public SuccessResponse<List<ProcessorWorkResponse>> workNos(@RequestParam(name = "inquiryId") Long inquiryId) {
        return SuccessResponse.of(processorService.workNos(inquiryId));
    }

    /**
     * 분석 상태 조회
     */
    @Operation(summary = "선택한 차수 분석 상태")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = ProcessorAnalysisResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/analysis")
    public SuccessResponse<ProcessorAnalysisResponse> analysis(@RequestParam(name = "processorId") Long processorId) {
        return SuccessResponse.of(processorService.analysis(processorId));
    }

    /**
     * 작업 실행 정보 조회
     */
    @Operation(summary = "선택한 차수 작업 실행 정보")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = ProcessorExecutionResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/execution")
    public SuccessResponse<ProcessorExecutionResponse> execution(@RequestParam(name = "processorId") Long processorId) {
        return SuccessResponse.of(processorService.execution(processorId));
    }

    /**
     * 처리 결과 조회
     */
    @Operation(summary = "선택한 차수 처리 결과")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = ProcessorResultResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/result")
    public SuccessResponse<ProcessorResultResponse> result(@RequestParam(name = "processorId") Long processorId) {
        return SuccessResponse.of(processorService.result(processorId));
    }

    /**
     * 작업 실행 조건 수정
     */
    @Operation(summary = "작업 실행 조건 저장")
    @ApiResponse(responseCode = "200", description = "저장 성공")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PutMapping("/execution")
    public SuccessResponse<Void> updateExecution(@Valid @RequestBody ProcessorExecutionRequest request) {
        processorService.updateExecution(request);
        return SuccessResponse.ok();
    }
}
