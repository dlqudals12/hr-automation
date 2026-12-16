package com.hr.customer.domain.setting.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.customer.domain.setting.service.SettingCodeService;
import com.hr.customer.domain.setting.dto.request.SettingCodeRequest;
import com.hr.customer.domain.setting.dto.request.SettingCodeUpdateRequest;
import com.hr.customer.domain.setting.dto.request.SettingCodeUseRequest;
import com.hr.customer.domain.setting.dto.response.SettingCodeResponse;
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
 * 프로젝트 설정 항목 정의 요청을 Service로 전달한다.
 */
@Tag(name = "프로젝트 설정 항목 정의")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SettingCodeController {

    private final SettingCodeService settingCodeService;

    /**
     * 설정 코드 목록 조회
     */
    @Operation(summary = "프로젝트 설정 항목 정의 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = SettingCodeResponse.class)))
    @Secured("ROLE_ADMIN")
    @GetMapping("/setting-codes")
    public SuccessResponse<List<SettingCodeResponse>> settingCodes(@RequestParam(name = "settingType", required = false) String settingType, @RequestParam(name = "settingCode", required = false) String settingCode, @RequestParam(name = "settingName", required = false) String settingName, @RequestParam(name = "useYn", required = false) Boolean useYn) {
        return SuccessResponse.of(settingCodeService.settingCodes(settingType, settingCode, settingName, useYn));
    }

    /**
     * 설정 코드 조회
     */
    @Operation(summary = "프로젝트 설정 항목 정의 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = SettingCodeResponse.class)))
    @Secured("ROLE_ADMIN")
    @GetMapping("/setting-codes/{id}")
    public SuccessResponse<SettingCodeResponse> settingCode(@PathVariable(name = "id") Long id) {
        return SuccessResponse.of(settingCodeService.settingCode(id));
    }

    /**
     * 설정 코드 등록
     */
    @Operation(summary = "프로젝트 설정 항목 정의 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping("/setting-codes")
    public SuccessResponse<Void> register(@Valid @RequestBody SettingCodeRequest request) {
        settingCodeService.register(request);
        return SuccessResponse.ok();
    }

    /**
     * 설정 코드 수정
     */
    @Operation(summary = "프로젝트 설정 항목 정의 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/setting-codes")
    public SuccessResponse<Void> update(@Valid @RequestBody SettingCodeUpdateRequest request) {
        settingCodeService.update(request.getId(), request);
        return SuccessResponse.ok();
    }

    /**
     * 설정 코드 사용 여부 변경
     */
    @Operation(summary = "프로젝트 설정 항목 정의 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/setting-codes/use")
    public SuccessResponse<Void> use(@Valid @RequestBody SettingCodeUseRequest request) {
        settingCodeService.use(request.getId(), request.getUseYn());
        return SuccessResponse.ok();
    }
}
