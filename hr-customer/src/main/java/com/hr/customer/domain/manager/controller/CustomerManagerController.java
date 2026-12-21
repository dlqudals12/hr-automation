package com.hr.customer.domain.manager.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.customer.domain.manager.dto.request.CustomerManagerRequest;
import com.hr.customer.domain.manager.dto.request.CustomerManagerUpdateRequest;
import com.hr.customer.domain.manager.dto.request.CustomerManagerUseRequest;
import com.hr.customer.domain.manager.dto.response.CustomerManagerResponse;
import com.hr.customer.domain.manager.service.CustomerManagerService;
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
 * 고객사 담당자 관리 요청을 Service로 전달한다.
 */
@Tag(name = "고객사 담당자 관리")
@RestController
@RequestMapping("/api/v1/customer-managers")
@RequiredArgsConstructor
public class CustomerManagerController {

    private final CustomerManagerService customerManagerService;

    /**
     * 고객사 담당자 목록 조회
     */
    @Operation(summary = "고객사 담당자 관리 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = CustomerManagerResponse.class)))
    @Secured("ROLE_ADMIN")
    @GetMapping("")
    public SuccessResponse<List<CustomerManagerResponse>> managers(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String managerName,
            @RequestParam(required = false) String externalPid,
            @RequestParam(required = false) Boolean useYn) {
        return SuccessResponse.of(customerManagerService.managers(customerId, managerName, externalPid, useYn));
    }

    /**
     * 고객사 담당자 조회
     */
    @Operation(summary = "고객사 담당자 관리 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = CustomerManagerResponse.class)))
    @Secured("ROLE_ADMIN")
    @GetMapping("{id}")
    public SuccessResponse<CustomerManagerResponse> manager(@PathVariable Long id) {
        return SuccessResponse.of(customerManagerService.manager(id));
    }

    /**
     * 고객사 담당자 등록
     */
    @Operation(summary = "고객사 담당자 관리 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping("")
    public SuccessResponse<Void> register(@Valid @RequestBody CustomerManagerRequest request) {
        customerManagerService.register(request.getCustomerId(), request);
        return SuccessResponse.ok();
    }

    /**
     * 고객사 담당자 수정
     */
    @Operation(summary = "고객사 담당자 관리 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("")
    public SuccessResponse<Void> update(@Valid @RequestBody CustomerManagerUpdateRequest request) {
        customerManagerService.update(request.getId(), request);
        return SuccessResponse.ok();
    }

    /**
     * 고객사 담당자 사용 여부 변경
     */
    @Operation(summary = "고객사 담당자 관리 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("use")
    public SuccessResponse<Void> use(@Valid @RequestBody CustomerManagerUseRequest request) {
        customerManagerService.use(request.getId(), request.getUseYn());
        return SuccessResponse.ok();
    }
}
