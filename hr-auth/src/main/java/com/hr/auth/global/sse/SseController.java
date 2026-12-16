package com.hr.auth.global.sse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 인증된 사용자의 공통 SSE 연결을 연다.
 */
@Tag(name = "실시간 이벤트")
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class SseController {

    private final SseService sseService;

    /**
     * 실시간 이벤트 연결
     */
    @Operation(summary = "사용자 공통 SSE 연결")
    @ApiResponse(responseCode = "200", description = "연결 성공")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> stream(Authentication authentication) {
        // 전송 대상은 요청 파라미터가 아닌 JWT에서 확인된 로그인 ID다.
        SseEmitter emitter = sseService.connect(authentication.getName());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .header("X-Accel-Buffering", "no")
                .body(emitter);
    }
}
