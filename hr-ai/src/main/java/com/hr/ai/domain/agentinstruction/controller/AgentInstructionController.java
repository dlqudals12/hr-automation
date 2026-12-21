package com.hr.ai.domain.agentinstruction.controller;

import com.hr.ai.domain.agentinstruction.dto.request.AgentInstructionDeleteRequest;
import com.hr.ai.domain.agentinstruction.dto.request.AgentInstructionGlobalRequest;
import com.hr.ai.domain.agentinstruction.dto.request.AgentInstructionRequest;
import com.hr.ai.domain.agentinstruction.dto.request.AgentInstructionUpdateRequest;
import com.hr.ai.domain.agentinstruction.dto.response.AgentInstructionProjectResponse;
import com.hr.ai.domain.agentinstruction.dto.response.AgentInstructionResponse;
import com.hr.ai.domain.agentinstruction.service.AgentInstructionService;
import com.hr.core.global.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * 회사 공통 및 프로젝트 지침 관리 API를 제공한다.
 */
@Tag(name = "AI 지침 관리", description = "회사 공통 지침과 공통 프로젝트 지침 관리")
@RestController
@RequestMapping("/api/v1/agent-instructions")
@RequiredArgsConstructor
public class AgentInstructionController {

    private final AgentInstructionService agentInstructionService;

    /**
     * 회사 공통 지침 조회
     */
    @Operation(summary = "회사 공통 지침 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = AgentInstructionResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/company")
    public SuccessResponse<AgentInstructionResponse> globalInstruction() {
        // 조회 시 단일 지침 편집 화면의 초기값도 제공한다.
        return SuccessResponse.of(agentInstructionService.globalInstruction());
    }

    /**
     * 회사 공통 지침 저장
     */
    @Operation(summary = "회사 공통 지침 저장")
    @ApiResponse(responseCode = "200", description = "저장 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/company")
    public SuccessResponse<Void> writeGlobal(@Valid @RequestBody AgentInstructionGlobalRequest request,
                                             Principal principal) {
        // 관리자 로그인 ID로 작성 이력을 기록한다.
        agentInstructionService.writeGlobal(request.getContent(), principal.getName());
        return SuccessResponse.ok();
    }

    /**
     * 공통 프로젝트 지침 목록 조회
     */
    @Operation(summary = "공통 프로젝트 지침 목록 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = AgentInstructionResponse.class))))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/company-project")
    public SuccessResponse<List<AgentInstructionResponse>> instructions() {
        // 프로젝트 지침 관리 목록을 반환한다.
        return SuccessResponse.of(agentInstructionService.instructions());
    }

    /**
     * 공통 프로젝트 지침 상세 조회
     */
    @Operation(summary = "공통 프로젝트 지침 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = AgentInstructionResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/company-project/detail")
    public SuccessResponse<AgentInstructionResponse> instruction(@RequestParam Long id) {
        // 선택한 지침의 편집 또는 미리보기 데이터를 반환한다.
        return SuccessResponse.of(agentInstructionService.instruction(id));
    }

    /**
     * 지침 적용 프로젝트 검색
     */
    @Operation(summary = "지침 적용 프로젝트 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = AgentInstructionProjectResponse.class))))
    @Secured("ROLE_ADMIN")
    @GetMapping("/company-project/projects")
    public SuccessResponse<List<AgentInstructionProjectResponse>> projects(@RequestParam(required = false) String keyword) {
        // 고객사명 또는 프로젝트명으로 다중 선택 후보를 검색한다.
        return SuccessResponse.of(agentInstructionService.projects(keyword));
    }

    /**
     * 공통 프로젝트 지침 등록
     */
    @Operation(summary = "공통 프로젝트 지침 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping("/company-project")
    public SuccessResponse<Void> register(@Valid @RequestBody AgentInstructionRequest request) {
        // 지침과 선택된 프로젝트를 함께 등록한다.
        agentInstructionService.register(request);
        return SuccessResponse.ok();
    }

    /**
     * 공통 프로젝트 지침 수정
     */
    @Operation(summary = "공통 프로젝트 지침 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/company-project")
    public SuccessResponse<Void> update(@Valid @RequestBody AgentInstructionUpdateRequest request) {
        // 지침 본문과 프로젝트 선택값을 함께 반영한다.
        agentInstructionService.update(request);
        return SuccessResponse.ok();
    }

    /**
     * 공통 프로젝트 지침 삭제
     */
    @Operation(summary = "공통 프로젝트 지침 삭제")
    @ApiResponse(responseCode = "200", description = "삭제 성공")
    @Secured("ROLE_ADMIN")
    @DeleteMapping("/company-project")
    public SuccessResponse<Void> delete(@Valid @RequestBody AgentInstructionDeleteRequest request) {
        // 지침 삭제 시 프로젝트 연결도 함께 정리한다.
        agentInstructionService.delete(request.getId());
        return SuccessResponse.ok();
    }
}
