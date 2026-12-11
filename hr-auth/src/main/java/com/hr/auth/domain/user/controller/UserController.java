package com.hr.auth.domain.user.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.auth.domain.user.dto.request.UserRequest;
import com.hr.auth.domain.user.dto.request.UserUpdateRequest;
import com.hr.auth.domain.user.dto.request.UserUseRequest;
import com.hr.auth.domain.user.dto.response.UserResponse;
import com.hr.auth.domain.user.service.UserService;
import com.hr.core.data.model.entity.user.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 사용자 관리 API 요청을 Service로 전달한다.
 */
@Tag(name = "사용자 관리")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 조건별 사용자 목록을 반환한다.
     */
    @Operation(summary = "사용자 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @Secured("ROLE_ADMIN")
    @GetMapping
    public SuccessResponse<List<UserResponse>> users(@RequestParam(required = false) String loginId,
                                     @RequestParam(required = false) String userName,
                                     @RequestParam(required = false) Long teamId,
                                     @RequestParam(required = false) Long groupId,
                                     @RequestParam(required = false) Role roleType,
                                     @RequestParam(required = false) Boolean useYn) {
        return SuccessResponse.of(userService.users(loginId, userName, teamId, groupId, roleType, useYn));
    }

    /**
     * 사용자 상세 정보를 반환한다.
     */
    @Operation(summary = "사용자 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @Secured("ROLE_ADMIN")
    @GetMapping("/{id}")
    public SuccessResponse<UserResponse> user(@PathVariable Long id) {
        return SuccessResponse.of(userService.user(id));
    }

    /**
     * 사용자 등록 요청을 처리한다.
     */
    @Operation(summary = "사용자 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping
    public SuccessResponse<Void> register(@Valid @RequestBody UserRequest request) {
        userService.register(request);
        return SuccessResponse.ok();
    }

    /**
     * 사용자 수정 요청을 처리한다.
     */
    @Operation(summary = "사용자 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/{id}")
    public SuccessResponse<Void> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        userService.update(id, request);
        return SuccessResponse.ok();
    }

    /**
     * 사용자 사용 여부를 변경한다.
     */
    @Operation(summary = "사용자 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/{id}/use")
    public SuccessResponse<Void> use(@PathVariable Long id, @Valid @RequestBody UserUseRequest request) {
        userService.use(id, request.getUseYn());
        return SuccessResponse.ok();
    }
}
