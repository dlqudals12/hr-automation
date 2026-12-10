package com.hr.member.domain.user.controller;

import com.hr.member.domain.user.dto.request.UserRequest;
import com.hr.member.domain.user.dto.request.UserUpdateRequest;
import com.hr.member.domain.user.dto.response.UserResponse;
import com.hr.member.domain.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "회원", description = "회원 API")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService users;

    /**
     * 회원 목록을 반환한다.
     */
    @Operation(summary = "회원 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping
    public List<UserResponse> users() {
        return users.users();
    }

    /**
     * 회원을 등록하고 로그인 ID·팀을 검증한다.
     */
    @Operation(summary = "회원을 등록하고 로그인 ID·팀을 검증한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PostMapping
    public UserResponse register(@Valid @RequestBody UserRequest request) {
        return users.register(request);
    }

    /**
     * 관리자의 회원 정보 변경 요청을 처리한다.
     */
    @Operation(summary = "관리자의 회원 정보 변경 요청을 처리한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return users.update(id, request);
    }
}
