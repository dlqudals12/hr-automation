package com.hr.inquiry.domain.category.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.inquiry.domain.category.dto.request.InquiryCategoryRequest;
import com.hr.inquiry.domain.category.dto.request.InquiryCategoryUpdateRequest;
import com.hr.inquiry.domain.category.dto.request.InquiryCategoryUseRequest;
import com.hr.core.data.dto.response.InquiryCategoryResponse;
import com.hr.inquiry.domain.category.service.InquiryCategoryService;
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

import java.util.List;

/**
 * 문의 카테고리 관리와 입력 선택 API를 제공한다.
 */
@Tag(name = "문의 카테고리")
@RestController
@RequestMapping("/api/v1/inquiry-categories")
@RequiredArgsConstructor
public class InquiryCategoryController {
    private final InquiryCategoryService inquiryCategoryService;

    /**
     * 문의 카테고리 목록 조회
     */
    @Operation(summary = "문의 카테고리 목록")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = InquiryCategoryResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping
    public SuccessResponse<Page<InquiryCategoryResponse>> categories(
            @RequestParam(name = "keyword", required = false) String keyword, @RequestParam(name = "useYn", required = false) Boolean useYn,
            @RequestParam(name = "page", defaultValue = "0") int page, @RequestParam(name = "size", defaultValue = "20") int size) {
        return SuccessResponse.of(inquiryCategoryService.categories(keyword, useYn, PageRequest.of(page, size)));
    }

    /**
     * 문의 카테고리 선택 목록 조회
     */
    @Operation(summary = "문의 카테고리 선택 목록")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = InquiryCategoryResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/options")
    public SuccessResponse<List<InquiryCategoryResponse>> options() {
        return SuccessResponse.of(inquiryCategoryService.options());
    }

    /**
     * 문의 카테고리 등록
     */
    @Operation(summary = "문의 카테고리 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping
    public SuccessResponse<Void> register(@Valid @RequestBody InquiryCategoryRequest request) {
        inquiryCategoryService.register(request);
        return SuccessResponse.ok();
    }

    /**
     * 문의 카테고리 수정
     */
    @Operation(summary = "문의 카테고리 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping
    public SuccessResponse<Void> update(@Valid @RequestBody InquiryCategoryUpdateRequest request) {
        inquiryCategoryService.update(request);
        return SuccessResponse.ok();
    }

    /**
     * 문의 카테고리 사용 여부 변경
     */
    @Operation(summary = "문의 카테고리 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/use")
    public SuccessResponse<Void> use(@Valid @RequestBody InquiryCategoryUseRequest request) {
        inquiryCategoryService.use(request.getId(), request.getUseYn());
        return SuccessResponse.ok();
    }
}
