package com.hr.ai.domain.session.controller;

import com.hr.ai.domain.session.dto.request.AgentMessageRequest;
import com.hr.ai.domain.session.dto.request.AgentReanalysisRequest;
import com.hr.ai.domain.session.dto.response.*;
import com.hr.ai.domain.session.service.AgentSessionService;
import com.hr.core.global.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 문의 AI 세션 조회와 비동기 대화 및 재분석 접수를 제공한다.
 */
@RestController
@Tag(name = "AI 작업 세션")
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class AgentSessionController {

    private final AgentSessionService agentSessionService;

    /**
     * 문의 작업 세션 조회
     */
    @Operation(summary = "문의 작업 세션 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = AgentSessionResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/agent-sessions/inquiry")
    public SuccessResponse<AgentSessionResponse> session(@RequestParam Long inquiryId, Authentication auth) {
        return SuccessResponse.of(agentSessionService.session(inquiryId, auth.getName()));
    }

    /**
     * 문의 대화 목록 조회
     */
    @Operation(summary = "문의 대화 목록 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = AgentMessagePageResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/agent-sessions/messages")
    public SuccessResponse<AgentMessagePageResponse> messages(@RequestParam Long inquiryId,
            @RequestParam(required = false) Long beforeMessageId, @RequestParam(defaultValue = "30") int size,
            Authentication auth) {
        return SuccessResponse.of(agentSessionService.messages(inquiryId, beforeMessageId, size, auth.getName()));
    }

    /**
     * 문의 대화 단건 조회
     */
    @Operation(summary = "문의 대화 메시지 한 건 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = AgentMessageResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/agent-sessions/messages/{messageId}")
    public SuccessResponse<AgentMessageResponse> message(@PathVariable Long messageId, Authentication auth) {
        return SuccessResponse.of(agentSessionService.message(messageId, auth.getName()));
    }

    /**
     * 문의 대화 전송
     */
    @Operation(summary = "문의 질문과 첨부 저장 및 AI 대화 접수")
    @ApiResponse(responseCode = "200", description = "저장된 질문", content = @Content(schema = @Schema(implementation = AgentMessageResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PostMapping(value = "/agent-sessions/messages", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SuccessResponse<AgentMessageResponse> send(@Valid @RequestPart AgentMessageRequest message,
            @RequestPart(required = false) List<MultipartFile> files, Authentication auth) throws IOException {
        return SuccessResponse.of(agentSessionService.send(message, files == null ? List.of() : files, auth.getName()));
    }

    /**
     * 현재 차수 재분석 접수
     */
    @Operation(summary = "실행 준비 상태의 기존 작업 차수 재분석 접수")
    @ApiResponse(responseCode = "200", description = "재분석을 접수한 차수", content = @Content(schema = @Schema(implementation = AgentReanalysisResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PostMapping("/processors/reanalyze")
    public SuccessResponse<AgentReanalysisResponse> reanalyze(@Valid @RequestBody AgentReanalysisRequest request, Authentication auth) {
        return SuccessResponse.of(agentSessionService.reanalyze(request, auth.getName()));
    }
}
