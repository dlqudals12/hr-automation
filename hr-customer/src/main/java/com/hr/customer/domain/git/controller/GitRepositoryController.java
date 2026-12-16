package com.hr.customer.domain.git.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.customer.domain.git.dto.request.GitCloneRequest;
import com.hr.customer.domain.git.dto.request.GitRepositoryRequest;
import com.hr.customer.domain.git.dto.request.GitRepositoryUpdateRequest;
import com.hr.customer.domain.git.dto.request.GitRepositoryUseRequest;
import com.hr.customer.domain.git.dto.response.GitHistoryResponse;
import com.hr.customer.domain.git.dto.response.GitRepositoryResponse;
import com.hr.customer.domain.git.service.GitRepositoryService;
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
 * 프로젝트 Git 저장소 설정과 clone 요청을 Service에 전달한다.
 */
@Tag(name = "프로젝트 Git 저장소 관리")
@RestController
@RequestMapping("/api/v1/git-repositories")
@RequiredArgsConstructor
public class GitRepositoryController {

    private final GitRepositoryService gitRepositoryService;

    /**
     * Git 저장소 목록 조회
     */
    @Operation(summary = "프로젝트 Git 저장소 목록")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = GitRepositoryResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping
    public SuccessResponse<List<GitRepositoryResponse>> repositories(@RequestParam(name = "projectId") Long projectId) {
        return SuccessResponse.of(gitRepositoryService.repositories(projectId));
    }

    /**
     * Git 저장소 상세 조회
     */
    @Operation(summary = "프로젝트 Git 저장소 상세")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = GitRepositoryResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/detail")
    public SuccessResponse<GitRepositoryResponse> repository(@RequestParam(name = "projectId") Long projectId,
                                                              @RequestParam(name = "gitRepositoryId") Long repositoryId) {
        return SuccessResponse.of(gitRepositoryService.repository(projectId, repositoryId));
    }

    /**
     * Git 작업 이력 조회
     */
    @Operation(summary = "저장소 Git 작업 이력")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = GitHistoryResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/history")
    public SuccessResponse<List<GitHistoryResponse>> histories(@RequestParam(name = "projectId") Long projectId,
                                                                 @RequestParam(name = "gitRepositoryId") Long repositoryId) {
        return SuccessResponse.of(gitRepositoryService.histories(projectId, repositoryId));
    }

    /**
     * Git 저장소 등록
     */
    @Operation(summary = "프로젝트 Git 저장소 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping
    public SuccessResponse<Void> register(@Valid @RequestBody GitRepositoryRequest request) {
        gitRepositoryService.register(request);
        return SuccessResponse.ok();
    }

    /**
     * Git 저장소 수정
     */
    @Operation(summary = "프로젝트 Git 저장소 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping
    public SuccessResponse<Void> update(@Valid @RequestBody GitRepositoryUpdateRequest request) {
        gitRepositoryService.update(request);
        return SuccessResponse.ok();
    }

    /**
     * Git 저장소 사용 여부 변경
     */
    @Operation(summary = "Git 저장소 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/use")
    public SuccessResponse<Void> use(@Valid @RequestBody GitRepositoryUseRequest request) {
        gitRepositoryService.use(request);
        return SuccessResponse.ok();
    }

    /**
     * Git 저장소 clone
     */
    @Operation(summary = "Git 저장소 clone 및 카테고리 세션 준비")
    @ApiResponse(responseCode = "200", description = "Clone 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping("/clone")
    public SuccessResponse<Void> cloneRepository(@Valid @RequestBody GitCloneRequest request) {
        gitRepositoryService.cloneRepository(request);
        return SuccessResponse.ok();
    }
}
