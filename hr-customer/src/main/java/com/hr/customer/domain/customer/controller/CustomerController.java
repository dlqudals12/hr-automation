package com.hr.customer.domain.customer.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.customer.domain.customer.service.CustomerService;
import com.hr.customer.domain.customer.dto.request.CustomerRequest;
import com.hr.customer.domain.customer.dto.request.CustomerUpdateRequest;
import com.hr.customer.domain.customer.dto.request.CustomerUseRequest;
import com.hr.customer.domain.customer.dto.response.CustomerResponse;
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
 * 고객사 관리 요청을 Service로 전달한다.
 */
@Tag(name = "고객사 관리")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    /**
     * 고객사 목록 조회
     */
    @Operation(summary = "고객사 관리 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = CustomerResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/customers")
    public SuccessResponse<List<CustomerResponse>> customers(@RequestParam(name = "customerName", required = false) String customerName, @RequestParam(name = "customerCode", required = false) String customerCode, @RequestParam(name = "useYn", required = false) Boolean useYn) {
        return SuccessResponse.of(customerService.customers(customerName, customerCode, useYn));
    }

    /**
     * 고객사 조회
     */
    @Operation(summary = "고객사 관리 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = CustomerResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/customers/{id}")
    public SuccessResponse<CustomerResponse> customer(@PathVariable(name = "id") Long id) {
        return SuccessResponse.of(customerService.customer(id));
    }

    /**
     * 고객사 등록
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
     * 고객사 수정
     */
    @Operation(summary = "고객사 관리 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/customers")
    public SuccessResponse<Void> update(@Valid @RequestBody CustomerUpdateRequest request) {
        customerService.update(request.getId(), request);
        return SuccessResponse.ok();
    }

    /**
     * 고객사 사용 여부 변경
     */
    @Operation(summary = "고객사 관리 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/customers/use")
    public SuccessResponse<Void> use(@Valid @RequestBody CustomerUseRequest request) {
        customerService.updateUse(request.getId(), request.getUseYn());
        return SuccessResponse.ok();
    }
}
