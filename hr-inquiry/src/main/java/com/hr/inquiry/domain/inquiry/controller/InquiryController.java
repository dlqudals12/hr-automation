package com.hr.inquiry.domain.inquiry.controller;

import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import com.hr.core.data.model.entity.inquiry.SourceType;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryRequest;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryStatusRequest;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryUpdateRequest;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryHistoryResponse;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryResponse;
import com.hr.inquiry.domain.inquiry.service.InquiryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;

import java.util.List;
import java.util.Map;

@Tag(name = "문의", description = "문의 API")
@RestController
@RequestMapping("/api/inquiries")
@RequiredArgsConstructor
public class InquiryController {

    private final InquiryService inquiries;

    /**
     * 서버에서 계산한 고객사 범위로 문의를 검색한다.
     */
    @Operation(summary = "서버에서 계산한 고객사 범위로 문의를 검색한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping
    public Page<InquiryResponse> inquiries(Authentication authentication,
            @RequestParam(defaultValue = "MY") String scope, @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) InquiryStatus inquiryStatus, @RequestParam(required = false) SourceType sourceType,
            @RequestParam(required = false) String keyword, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return inquiries.inquiries(authentication.getName(), scope, customerId, inquiryStatus, sourceType, keyword, page, size);
    }

    /**
     * 로그인 사용자에게 허용된 문의의 전체 상태별 건수를 반환한다.
     */
    @Operation(summary = "문의 상태별 건수 조회")
    @GetMapping("/status-counts")
    public Map<InquiryStatus, Long> statusCounts(Authentication authentication,
            @RequestParam(defaultValue = "MY") String scope, @RequestParam(required = false) Long customerId) {
        return inquiries.statusCounts(authentication.getName(), scope, customerId);
    }

    /**
     * 접근 가능한 문의 상세를 반환한다.
     */
    @Operation(summary = "접근 가능한 문의 상세를 반환한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping("/{id}")
    public InquiryResponse inquiry(@PathVariable Long id, Authentication authentication) {
        return inquiries.inquiry(id, authentication.getName());
    }

    /**
     * 접근 가능한 문의의 최초 등록 및 상태 변경 이력을 반환한다.
     */
    @Operation(summary = "문의 상태 변경 이력 조회")
    @GetMapping("/{id}/history")
    public List<InquiryHistoryResponse> histories(@PathVariable Long id, Authentication authentication) {
        return inquiries.histories(id, authentication.getName());
    }

    /**
     * 명시적 상태 변경 요청을 동일 트랜잭션의 이력 저장과 함께 처리한다.
     */
    @Operation(summary = "문의 상태 변경")
    @PatchMapping("/{id}/status")
    public InquiryResponse changeStatus(@PathVariable Long id, @Valid @RequestBody InquiryStatusRequest request,
                                        Authentication authentication) {
        return inquiries.changeStatus(id, request.getInquiryStatus(), authentication.getName());
    }

    /**
     * 고객사와 프로젝트의 관계를 확인하고 문의를 등록한다.
     */
    @Operation(summary = "고객사와 프로젝트의 관계를 확인하고 문의를 등록한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PostMapping
    public InquiryResponse register(@Valid @RequestBody InquiryRequest request, Authentication authentication) {
        return inquiries.register(request, authentication.getName());
    }

    /**
     * 권한과 프로젝트 관계를 확인한 뒤 문의를 수정한다.
     */
    @Operation(summary = "권한과 프로젝트 관계를 확인한 뒤 문의를 수정한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PutMapping("/{id}")
    public InquiryResponse update(@PathVariable Long id, @Valid @RequestBody InquiryUpdateRequest request,
                                                      Authentication authentication) {
        return inquiries.update(id, request, authentication.getName());
    }
}
