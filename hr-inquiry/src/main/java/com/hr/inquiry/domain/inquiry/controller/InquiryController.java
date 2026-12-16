package com.hr.inquiry.domain.inquiry.controller;

import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import com.hr.core.data.model.entity.inquiry.InquiryScope;
import com.hr.core.global.response.SuccessResponse;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryReplyRequest;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryRequest;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryStatusRequest;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryUpdateRequest;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryHistoryResponse;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryDashboardResponse;
import com.hr.core.data.dto.response.InquiryListResponse;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryRegisterResponse;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryResponse;
import com.hr.inquiry.domain.inquiry.service.InquiryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

/**
 * 문의 목록과 상세의 HTTP 요청을 업무 서비스로 전달한다.
 */
@Tag(name = "문의 관리")
@RestController
@RequestMapping("/api/v1/inquiries")
@RequiredArgsConstructor
public class InquiryController {
    private final InquiryService inquiryService;

    /**
     * 문의 대시보드 조회
     */
    @Operation(summary = "문의 대시보드")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = InquiryDashboardResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/dashboard")
    public SuccessResponse<InquiryDashboardResponse> dashboard() {
        return SuccessResponse.of(inquiryService.dashboard());
    }

    /**
     * 문의 목록 조회
     */
    @Operation(summary = "문의 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = InquiryListResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping
    public SuccessResponse<Page<InquiryListResponse>> inquiries(
            @RequestParam(name = "scope", defaultValue = "GROUP") InquiryScope scope,
            @RequestParam(name = "projectId", required = false) Long projectId,
            @RequestParam(name = "inquiryStatus", required = false) InquiryStatus inquiryStatus,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return SuccessResponse.of(inquiryService.inquiries(scope, projectId, inquiryStatus, keyword,
                PageRequest.of(page, size)));
    }

    /**
     * 문의 조회
     */
    @Operation(summary = "문의 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = InquiryResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/detail")
    public SuccessResponse<InquiryResponse> inquiry(@RequestParam(name = "inquiryId") Long inquiryId) {
        return SuccessResponse.of(inquiryService.inquiry(inquiryId));
    }

    /**
     * 문의 등록
     */
    @Operation(summary = "문의 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공", content = @Content(schema = @Schema(implementation = InquiryRegisterResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PostMapping
    public SuccessResponse<InquiryRegisterResponse> register(@Valid @RequestBody InquiryRequest request) {
        return SuccessResponse.of(inquiryService.register(request));
    }

    /**
     * 문의 수정
     */
    @Operation(summary = "문의 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PutMapping
    public SuccessResponse<Void> update(@Valid @RequestBody InquiryUpdateRequest request) {
        inquiryService.update(request);
        return SuccessResponse.ok();
    }

    /**
     * 문의 상태 변경
     */
    @Operation(summary = "문의 접수·반려")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PatchMapping("/status")
    public SuccessResponse<Void> status(@Valid @RequestBody InquiryStatusRequest request) {
        inquiryService.status(request);
        return SuccessResponse.ok();
    }

    /**
     * 답변 완료
     */
    @Operation(summary = "문의 답변 완료")
    @ApiResponse(responseCode = "200", description = "답변 완료")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PostMapping("/reply")
    public SuccessResponse<Void> reply(@Valid @RequestBody InquiryReplyRequest request) {
        inquiryService.reply(request);
        return SuccessResponse.ok();
    }

    /**
     * 문의 이력 조회
     */
    @Operation(summary = "문의 처리 이력")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = InquiryHistoryResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/history")
    public SuccessResponse<Page<InquiryHistoryResponse>> histories(
            @RequestParam(name = "inquiryId") Long inquiryId, @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return SuccessResponse.of(inquiryService.histories(inquiryId, PageRequest.of(page, size)));
    }
}
