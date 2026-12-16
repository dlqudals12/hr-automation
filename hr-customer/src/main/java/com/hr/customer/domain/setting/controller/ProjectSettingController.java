package com.hr.customer.domain.setting.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.customer.domain.setting.service.ProjectSettingService;
import com.hr.customer.domain.setting.dto.request.ProjectSettingRequest;
import com.hr.customer.domain.setting.dto.request.ProjectSettingUpdateRequest;
import com.hr.customer.domain.setting.dto.request.ProjectSettingUseRequest;
import com.hr.customer.domain.setting.dto.response.ProjectSettingResponse;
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
 * 프로젝트별 설정값 관리 요청을 Service로 전달한다.
 */
@Tag(name = "프로젝트별 설정값 관리")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProjectSettingController {

    private final ProjectSettingService projectSettingService;

    /**
     * 프로젝트 설정 목록 조회
     */
    @Operation(summary = "프로젝트별 설정값 관리 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = ProjectSettingResponse.class)))
    @Secured("ROLE_ADMIN")
    @GetMapping("/project-settings")
    public SuccessResponse<List<ProjectSettingResponse>> projectSettings(@RequestParam(name = "projectId") Long projectId, @RequestParam(name = "environmentType", required = false) String environmentType, @RequestParam(name = "settingGroupCode", required = false) String settingGroupCode, @RequestParam(name = "useYn", required = false) Boolean useYn) {
        return SuccessResponse.of(projectSettingService.projectSettings(projectId, environmentType, settingGroupCode, useYn));
    }

    /**
     * 프로젝트 설정 조회
     */
    @Operation(summary = "프로젝트별 설정값 관리 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = ProjectSettingResponse.class)))
    @Secured("ROLE_ADMIN")
    @GetMapping("/project-settings/detail")
    public SuccessResponse<ProjectSettingResponse> projectSetting(@RequestParam(name = "projectId") Long projectId, @RequestParam(name = "id") Long id) {
        return SuccessResponse.of(projectSettingService.projectSetting(id, projectId));
    }

    /**
     * 프로젝트 설정 등록
     */
    @Operation(summary = "프로젝트별 설정값 관리 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping("/project-settings")
    public SuccessResponse<Void> register(@Valid @RequestBody ProjectSettingRequest request) {
        projectSettingService.register(request.getProjectId(), request);
        return SuccessResponse.ok();
    }

    /**
     * 프로젝트 설정 수정
     */
    @Operation(summary = "프로젝트별 설정값 관리 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/project-settings")
    public SuccessResponse<Void> update(@Valid @RequestBody ProjectSettingUpdateRequest request) {
        projectSettingService.update(request.getId(), request.getProjectId(), request);
        return SuccessResponse.ok();
    }

    /**
     * 프로젝트 설정 사용 여부 변경
     */
    @Operation(summary = "프로젝트별 설정값 관리 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/project-settings/use")
    public SuccessResponse<Void> use(@Valid @RequestBody ProjectSettingUseRequest request) {
        projectSettingService.use(request.getId(), request.getProjectId(), request.getUseYn());
        return SuccessResponse.ok();
    }
}
