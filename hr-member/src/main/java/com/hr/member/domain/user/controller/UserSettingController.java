package com.hr.member.domain.user.controller;

import com.hr.member.domain.user.dto.request.SettingRequest;
import com.hr.member.domain.user.dto.response.SettingResponse;
import com.hr.member.domain.user.service.UserSettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "개인 설정", description = "개인 설정 API")
@RestController
@RequestMapping("/api/me/settings")
@RequiredArgsConstructor
public class UserSettingController {

    private final UserSettingService settings;

    /**
     * 로그인 사용자의 설정을 조회한다.
     */
    @Operation(summary = "로그인 사용자의 설정을 조회한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping
    public SettingResponse setting(Authentication authentication) {
        return settings.setting(authentication.getName());
    }

    /**
     * 로그인 사용자 자신의 설정만 저장한다.
     */
    @Operation(summary = "로그인 사용자 자신의 설정만 저장한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PutMapping
    public SettingResponse update(@Valid @RequestBody SettingRequest request, Authentication authentication) {
        return settings.update(request, authentication.getName());
    }
}
