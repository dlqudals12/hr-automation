package com.hr.customer.domain.setting.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.customer.domain.setting.service.ProjectSettingService;
import com.hr.customer.domain.setting.dto.request.ProjectSettingRequest;
import com.hr.customer.domain.setting.dto.request.ProjectSettingUpdateRequest;
import com.hr.customer.domain.setting.dto.request.ProjectSettingUseRequest;
import com.hr.customer.domain.setting.dto.response.ProjectSettingResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 프로젝트별 설정값 관리 요청을 Service로 전달한다.
 */
@Tag(name = "프로젝트별 설정값 관리")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProjectSettingController {

    private final ProjectSettingService projectSettingService;

    /**
     * 검색 조건에 맞는 목록을 반환한다.
     */
    @Operation(summary = "프로젝트별 설정값 관리 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @Secured("ROLE_ADMIN")
    @GetMapping("/projects/{projectId}/settings")
    public SuccessResponse<List<ProjectSettingResponse>> projectSettings(@PathVariable Long projectId, @RequestParam(required = false) String environmentType, @RequestParam(required = false) String settingGroupCode, @RequestParam(required = false) Boolean useYn) {
        return SuccessResponse.of(projectSettingService.projectSettings(projectId, environmentType, settingGroupCode, useYn));
    }

    /**
     * 상세 정보를 반환한다.
     */
    @Operation(summary = "프로젝트별 설정값 관리 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @Secured("ROLE_ADMIN")
    @GetMapping("/projects/{projectId}/settings/{id}")
    public SuccessResponse<ProjectSettingResponse> projectSetting(@PathVariable Long projectId, @PathVariable Long id) {
        return SuccessResponse.of(projectSettingService.projectSetting(id, projectId));
    }

    /**
     * 새 정보를 등록한다.
     */
    @Operation(summary = "프로젝트별 설정값 관리 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping("/projects/{projectId}/settings")
    public SuccessResponse<Void> register(@PathVariable Long projectId, @Valid @RequestBody ProjectSettingRequest request) {
        projectSettingService.register(projectId, request);
        return SuccessResponse.ok();
    }

    /**
     * 기존 정보를 수정한다.
     */
    @Operation(summary = "프로젝트별 설정값 관리 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/projects/{projectId}/settings/{id}")
    public SuccessResponse<Void> update(@PathVariable Long projectId, @PathVariable Long id, @Valid @RequestBody ProjectSettingUpdateRequest request) {
        projectSettingService.update(id, projectId, request);
        return SuccessResponse.ok();
    }

    /**
     * 사용 여부를 변경한다.
     */
    @Operation(summary = "프로젝트별 설정값 관리 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/projects/{projectId}/settings/{id}/use")
    public SuccessResponse<Void> use(@PathVariable Long projectId, @PathVariable Long id, @Valid @RequestBody ProjectSettingUseRequest request) {
        projectSettingService.use(id, projectId, request.getUseYn());
        return SuccessResponse.ok();
    }
}
