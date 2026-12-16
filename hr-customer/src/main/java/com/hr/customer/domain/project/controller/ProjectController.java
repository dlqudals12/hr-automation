package com.hr.customer.domain.project.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.customer.domain.project.service.ProjectService;
import com.hr.customer.domain.project.dto.request.ProjectRequest;
import com.hr.customer.domain.project.dto.request.ProjectUpdateRequest;
import com.hr.customer.domain.project.dto.request.ProjectUseRequest;
import com.hr.customer.domain.project.dto.response.ProjectResponse;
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
 * 프로젝트 관리 요청을 Service로 전달한다.
 */
@Tag(name = "프로젝트 관리")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    /**
     * 프로젝트 목록 조회
     */
    @Operation(summary = "프로젝트 관리 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = ProjectResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/projects")
    public SuccessResponse<List<ProjectResponse>> projects(@RequestParam(name = "customerId", required = false) Long customerId, @RequestParam(name = "projectName", required = false) String projectName, @RequestParam(name = "projectCode", required = false) String projectCode, @RequestParam(name = "groupId", required = false) Long groupId, @RequestParam(name = "userId", required = false) Long userId, @RequestParam(name = "useYn", required = false) Boolean useYn) {
        return SuccessResponse.of(projectService.projects(customerId, projectName, projectCode, groupId, userId, useYn));
    }

    /**
     * 프로젝트 조회
     */
    @Operation(summary = "프로젝트 관리 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = ProjectResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/projects/{id}")
    public SuccessResponse<ProjectResponse> project(@PathVariable(name = "id") Long id) {
        return SuccessResponse.of(projectService.project(id));
    }

    /**
     * 프로젝트 등록
     */
    @Operation(summary = "프로젝트 관리 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping("/projects")
    public SuccessResponse<Void> register(@Valid @RequestBody ProjectRequest request) {
        projectService.register(request);
        return SuccessResponse.ok();
    }

    /**
     * 프로젝트 수정
     */
    @Operation(summary = "프로젝트 관리 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/projects")
    public SuccessResponse<Void> update(@Valid @RequestBody ProjectUpdateRequest request) {
        projectService.update(request.getId(), request);
        return SuccessResponse.ok();
    }

    /**
     * 프로젝트 사용 여부 변경
     */
    @Operation(summary = "프로젝트 관리 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/projects/use")
    public SuccessResponse<Void> use(@Valid @RequestBody ProjectUseRequest request) {
        projectService.use(request.getId(), request.getUseYn());
        return SuccessResponse.ok();
    }
}
