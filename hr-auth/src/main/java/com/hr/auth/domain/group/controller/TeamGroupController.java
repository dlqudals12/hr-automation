package com.hr.auth.domain.group.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.auth.domain.group.service.TeamGroupService;
import com.hr.auth.domain.group.dto.request.TeamGroupRequest;
import com.hr.auth.domain.group.dto.request.TeamGroupUpdateRequest;
import com.hr.auth.domain.group.dto.request.TeamGroupUseRequest;
import com.hr.auth.domain.group.dto.response.TeamGroupResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 팀 그룹 관리 요청을 Service로 전달한다.
 */
@Tag(name = "팀 그룹 관리")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TeamGroupController {

    private final TeamGroupService teamGroupService;

    /**
     * 검색 조건에 맞는 목록을 반환한다.
     */
    @Operation(summary = "팀 그룹 관리 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @Secured("ROLE_ADMIN")
    @GetMapping("/teams/{teamId}/groups")
    public SuccessResponse<List<TeamGroupResponse>> groups(@PathVariable Long teamId, @RequestParam(required = false) String groupName, @RequestParam(required = false) Boolean useYn) {
        return SuccessResponse.of(teamGroupService.groups(teamId, groupName, useYn));
    }

    /**
     * 상세 정보를 반환한다.
     */
    @Operation(summary = "팀 그룹 관리 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @Secured("ROLE_ADMIN")
    @GetMapping("/groups/{id}")
    public SuccessResponse<TeamGroupResponse> group(@PathVariable Long id) {
        return SuccessResponse.of(teamGroupService.group(id));
    }

    /**
     * 새 정보를 등록한다.
     */
    @Operation(summary = "팀 그룹 관리 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping("/teams/{teamId}/groups")
    public SuccessResponse<Void> register(@PathVariable Long teamId, @Valid @RequestBody TeamGroupRequest request) {
        teamGroupService.register(teamId, request);
        return SuccessResponse.ok();
    }

    /**
     * 기존 정보를 수정한다.
     */
    @Operation(summary = "팀 그룹 관리 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/groups/{id}")
    public SuccessResponse<Void> update(@PathVariable Long id, @Valid @RequestBody TeamGroupUpdateRequest request) {
        teamGroupService.update(id, request);
        return SuccessResponse.ok();
    }

    /**
     * 사용 여부를 변경한다.
     */
    @Operation(summary = "팀 그룹 관리 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/groups/{id}/use")
    public SuccessResponse<Void> use(@PathVariable Long id, @Valid @RequestBody TeamGroupUseRequest request) {
        teamGroupService.use(id, request.getUseYn());
        return SuccessResponse.ok();
    }
}
