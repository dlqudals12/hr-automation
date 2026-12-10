package com.hr.customer.domain.project.controller;

import com.hr.customer.domain.project.dto.request.EnvironmentRequest;
import com.hr.customer.domain.project.dto.request.ProjectRequest;
import com.hr.customer.domain.project.dto.request.ProjectUpdate;
import com.hr.customer.domain.project.dto.response.EnvironmentResponse;
import com.hr.customer.domain.project.dto.response.ProjectResponse;
import com.hr.customer.domain.project.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "프로젝트", description = "프로젝트 API")
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projects;

    /**
     * 프로젝트 목록을 반환한다.
     */
    @Operation(summary = "프로젝트 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping
    public List<ProjectResponse> projects(Authentication authentication) {
        return projects.projects(authentication.getName());
    }

    /**
     * 고객사 존재를 확인하고 프로젝트를 등록한다.
     */
    @Operation(summary = "고객사 존재를 확인하고 프로젝트를 등록한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PostMapping
    public ProjectResponse register(@Valid @RequestBody ProjectRequest request) {
        return projects.register(request);
    }

    /**
     * 프로젝트 내용을 변경한다.
     */
    @Operation(summary = "프로젝트 내용을 변경한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PutMapping("/{id}")
    public ProjectResponse update(@PathVariable Long id, @Valid @RequestBody ProjectUpdate request) {
        return projects.update(id, request);
    }

    /**
     * 프로젝트 환경을 조회한다.
     */
    @Operation(summary = "프로젝트 환경을 조회한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping("/{id}/environments")
    public List<EnvironmentResponse> environments(@PathVariable Long id) {
        return projects.environments(id);
    }

    /**
     * DEV/PROD 환경을 중복 없이 등록한다.
     */
    @Operation(summary = "DEV/PROD 환경을 중복 없이 등록한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PostMapping("/{id}/environments")
    public EnvironmentResponse registerEnvironment(@PathVariable Long id,
                                                                                       @Valid @RequestBody EnvironmentRequest request) {
        return projects.registerEnvironment(id, request);
    }
}
