package com.hr.customer.domain.customer.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.customer.domain.customer.service.CustomerService;
import com.hr.customer.domain.customer.dto.request.CustomerRequest;
import com.hr.customer.domain.customer.dto.request.CustomerUpdateRequest;
import com.hr.customer.domain.customer.dto.request.CustomerUseRequest;
import com.hr.customer.domain.customer.dto.response.CustomerResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 고객사 관리 요청을 Service로 전달한다.
 */
@Tag(name = "고객사 관리")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    /**
     * 검색 조건에 맞는 목록을 반환한다.
     */
    @Operation(summary = "고객사 관리 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/customers")
    public SuccessResponse<List<CustomerResponse>> customers(@RequestParam(required = false) String customerName, @RequestParam(required = false) String customerCode, @RequestParam(required = false) Boolean useYn) {
        return SuccessResponse.of(customerService.customers(customerName, customerCode, useYn));
    }

    /**
     * 상세 정보를 반환한다.
     */
    @Operation(summary = "고객사 관리 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/customers/{id}")
    public SuccessResponse<CustomerResponse> customer(@PathVariable Long id) {
        return SuccessResponse.of(customerService.customer(id));
    }

    /**
     * 새 정보를 등록한다.
     */
    @Operation(summary = "고객사 관리 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping("/customers")
    public SuccessResponse<Void> register(@Valid @RequestBody CustomerRequest request) {
        customerService.register(request);
        return SuccessResponse.ok();
    }

    /**
     * 기존 정보를 수정한다.
     */
    @Operation(summary = "고객사 관리 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/customers/{id}")
    public SuccessResponse<Void> update(@PathVariable Long id, @Valid @RequestBody CustomerUpdateRequest request) {
        customerService.update(id, request);
        return SuccessResponse.ok();
    }

    /**
     * 사용 여부를 변경한다.
     */
    @Operation(summary = "고객사 관리 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/customers/{id}/use")
    public SuccessResponse<Void> use(@PathVariable Long id, @Valid @RequestBody CustomerUseRequest request) {
        customerService.updateUse(id, request.getUseYn());
        return SuccessResponse.ok();
    }
}
