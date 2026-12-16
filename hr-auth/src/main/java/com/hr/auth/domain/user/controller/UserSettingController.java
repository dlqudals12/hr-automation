package com.hr.auth.domain.user.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.auth.domain.user.dto.request.SettingRequest;
import com.hr.auth.domain.user.dto.response.SettingResponse;
import com.hr.auth.domain.user.service.UserSettingService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "개인 설정", description = "개인 설정 API")
@RestController
@RequestMapping("/api/v1/me/settings")
@RequiredArgsConstructor
public class UserSettingController {

    private final UserSettingService userSettingService;

    /**
     * 사용자 설정 조회
     */
    @Operation(summary = "로그인 사용자의 설정을 조회한다.")
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = SettingResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping
    public SuccessResponse<SettingResponse> setting(Authentication authentication) {
        return SuccessResponse.of(userSettingService.setting(authentication.getName()));
    }

    /**
     * 사용자 설정 수정
     */
    @Operation(summary = "로그인 사용자 자신의 설정만 저장한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PutMapping
    public SuccessResponse<Void> update(@Valid @RequestBody SettingRequest request, Authentication authentication) {
        userSettingService.update(request, authentication.getName());
        return SuccessResponse.ok();
    }
}
