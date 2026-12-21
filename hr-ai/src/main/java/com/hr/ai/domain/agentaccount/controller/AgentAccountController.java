package com.hr.ai.domain.agentaccount.controller;

import com.hr.ai.cli.codex.CodexCli;
import com.hr.ai.domain.agentaccount.dto.request.AgentAccountAuthRequest;
import com.hr.ai.domain.agentaccount.dto.request.AgentAccountRequest;
import com.hr.ai.domain.agentaccount.dto.request.AgentAccountUpdateRequest;
import com.hr.ai.domain.agentaccount.dto.request.AgentAccountUseRequest;
import com.hr.ai.domain.agentaccount.dto.response.AgentAccountResponse;
import com.hr.ai.domain.agentaccount.dto.response.AgentDeviceAuthResponse;
import com.hr.ai.domain.agentaccount.service.AgentAccountAuthService;
import com.hr.ai.domain.agentaccount.service.AgentAccountService;
import com.hr.core.global.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 본인 Agent 계정의 관리·인증 요청을 Service에 전달한다.
 */
@Tag(name = "AI 계정 관리", description = "사용자별 Agent 계정과 Codex 인증 API")
@RestController
@RequestMapping("/api/v1/agent-accounts")
@RequiredArgsConstructor
public class AgentAccountController {

    private final AgentAccountService agentAccountService;
    private final AgentAccountAuthService agentAccountAuthService;
    private final CodexCli api;

    /**
     * Agent 계정 목록 조회
     */
    @Operation(summary = "회사 공통과 본인 개인 Agent 계정 목록 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = AgentAccountResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping
    public SuccessResponse<List<AgentAccountResponse>> accounts(Authentication authentication) {
        return SuccessResponse.of(agentAccountService.accounts(authentication.getName()));
    }

    /**
     * Agent 계정 상세 조회
     */
    @Operation(summary = "회사 공통 또는 본인 개인 Agent 계정 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = AgentAccountResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/detail")
    public SuccessResponse<AgentAccountResponse> account(@RequestParam(name = "agentAccountId") Long accountId,
                                                         Authentication authentication) {
        return SuccessResponse.of(agentAccountService.account(accountId, authentication.getName()));
    }

    /**
     * Agent 계정 등록
     */
    @Operation(summary = "본인 Agent 계정 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PostMapping
    public SuccessResponse<Void> register(@Valid @RequestBody AgentAccountRequest request,
                                          Authentication authentication) {
        agentAccountService.register(request, authentication.getName());
        return SuccessResponse.ok();
    }

    /**
     * Agent 계정 수정
     */
    @Operation(summary = "본인 Agent 계정 표시명과 사용 범위 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PutMapping
    public SuccessResponse<Void> update(@Valid @RequestBody AgentAccountUpdateRequest request,
                                        Authentication authentication) {
        agentAccountService.update(request, authentication.getName());
        return SuccessResponse.ok();
    }

    /**
     * Agent 계정 사용 여부 변경
     */
    @Operation(summary = "본인 Agent 계정 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PatchMapping("/use")
    public SuccessResponse<Void> use(@Valid @RequestBody AgentAccountUseRequest request,
                                     Authentication authentication) {
        agentAccountService.use(request.getId(), request.getUseYn(), authentication.getName());
        return SuccessResponse.ok();
    }

    /**
     * Agent 계정 삭제
     */
    @Operation(summary = "본인 Agent 계정 삭제")
    @ApiResponse(responseCode = "200", description = "삭제 성공")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @DeleteMapping("/{agentAccountId}")
    public SuccessResponse<Void> delete(@PathVariable(name = "agentAccountId") Long accountId,
                                        Authentication authentication) {
        agentAccountService.delete(accountId, authentication.getName());
        return SuccessResponse.ok();
    }

    /**
     * Agent 계정 인증 시작
     */
    @Operation(summary = "Codex Device Code 인증 시작")
    @ApiResponse(responseCode = "200", description = "인증 코드 발급 성공",
            content = @Content(schema = @Schema(implementation = AgentDeviceAuthResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PostMapping("/auth")
    public SuccessResponse<AgentDeviceAuthResponse> start(@Valid @RequestBody AgentAccountAuthRequest request,
                                                          Authentication authentication) {
        return SuccessResponse.of(agentAccountAuthService.start(request.getAgentAccountId(), authentication.getName()));
    }

    /**
     * Agent 계정 인증 완료 확인
     */
    @Operation(summary = "Codex Device Code 인증 완료 확인")
    @ApiResponse(responseCode = "200", description = "인증 완료")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PutMapping("/auth/complete")
    public SuccessResponse<Void> complete(@Valid @RequestBody AgentAccountAuthRequest request,
                                          Authentication authentication) {
        // 인증 파일과 CLI 상태 확인은 Service에서 수행한다.
        agentAccountAuthService.complete(request.getAgentAccountId(), authentication.getName());
        return SuccessResponse.ok();
    }

    /**
     * Agent 계정 인증 상태 조회
     */
    @Operation(summary = "본인 Agent 계정 인증 상태 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = AgentAccountResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/auth/status")
    public SuccessResponse<AgentAccountResponse> status(@RequestParam(name = "agentAccountId") Long accountId,
                                                        Authentication authentication) {
        return SuccessResponse.of(agentAccountAuthService.status(accountId, authentication.getName()));
    }

    /**
     * Agent 계정 인증 취소
     */
    @Operation(summary = "진행 중인 Codex 계정 인증 취소")
    @ApiResponse(responseCode = "200", description = "취소 성공")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PutMapping("/auth/cancel")
    public SuccessResponse<Void> cancel(@Valid @RequestBody AgentAccountAuthRequest request,
                                        Authentication authentication) {
        agentAccountAuthService.cancel(request.getAgentAccountId(), authentication.getName());
        return SuccessResponse.ok();
    }
}
