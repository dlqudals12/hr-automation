package com.hr.ai.domain.agentsetting.controller;

import com.hr.ai.domain.agentsetting.dto.request.AgentDefaultRequest;
import com.hr.ai.domain.agentsetting.dto.response.AgentSettingResponse;
import com.hr.ai.domain.agentsetting.service.AgentSettingService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 실행 가능한 Agent와 로그인 사용자 기본 선택의 조회·저장을 제공한다.
 */
@Tag(name = "AI Agent 설정")
@RestController
@RequestMapping("/api/v1/agents")
@RequiredArgsConstructor
public class AgentSettingController {

    private final AgentSettingService agentSettingService;

    /**
     * AI Agent 설정 조회
     */
    @Operation(summary = "지원 Agent와 로그인 사용자 기본 Agent 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(schema = @Schema(implementation = AgentSettingResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping
    public SuccessResponse<AgentSettingResponse> setting(Authentication authentication) {
        // 로그인 사용자의 Agent 선택 상태를 제공한다.
        return SuccessResponse.of(agentSettingService.setting(authentication.getName()));
    }

    /**
     * 기본 Agent 저장
     */
    @Operation(summary = "로그인 사용자 기본 Agent 저장")
    @ApiResponse(responseCode = "200", description = "저장 성공")
    @ApiResponse(responseCode = "400", description = "지원하지 않는 Agent 유형")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PatchMapping("/default")
    public SuccessResponse<Void> update(@Valid @RequestBody AgentDefaultRequest request,
                                        Authentication authentication) {
        // 인증된 사용자에게만 요청한 기본 Agent를 적용한다.
        agentSettingService.update(request.getAgentType(), authentication.getName());
        return SuccessResponse.ok();
    }
}
