package com.hr.auth.domain.group.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.auth.domain.group.service.TeamGroupService;
import com.hr.auth.domain.group.dto.request.TeamGroupRequest;
import com.hr.auth.domain.group.dto.request.TeamGroupUpdateRequest;
import com.hr.auth.domain.group.dto.request.TeamGroupUseRequest;
import com.hr.auth.domain.group.dto.response.TeamGroupResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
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
     * 팀 그룹 목록 조회
     */
    @Operation(summary = "팀 그룹 관리 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = TeamGroupResponse.class)))
    @Secured("ROLE_ADMIN")
    @GetMapping("/groups")
    public SuccessResponse<List<TeamGroupResponse>> groups(@RequestParam(name = "teamId") Long teamId, @RequestParam(name = "groupName", required = false) String groupName, @RequestParam(name = "useYn", required = false) Boolean useYn) {
        return SuccessResponse.of(teamGroupService.groups(teamId, groupName, useYn));
    }

    /**
     * 팀 그룹 조회
     */
    @Operation(summary = "팀 그룹 관리 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = TeamGroupResponse.class)))
    @Secured("ROLE_ADMIN")
    @GetMapping("/groups/{id}")
    public SuccessResponse<TeamGroupResponse> group(@PathVariable(name = "id") Long id) {
        return SuccessResponse.of(teamGroupService.group(id));
    }

    /**
     * 팀 그룹 등록
     */
    @Operation(summary = "팀 그룹 관리 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping("/groups")
    public SuccessResponse<Void> register(@Valid @RequestBody TeamGroupRequest request) {
        teamGroupService.register(request.getTeamId(), request);
        return SuccessResponse.ok();
    }

    /**
     * 팀 그룹 수정
     */
    @Operation(summary = "팀 그룹 관리 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/groups")
    public SuccessResponse<Void> update(@Valid @RequestBody TeamGroupUpdateRequest request) {
        teamGroupService.update(request.getId(), request);
        return SuccessResponse.ok();
    }

    /**
     * 팀 그룹 사용 여부 변경
     */
    @Operation(summary = "팀 그룹 관리 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/groups/use")
    public SuccessResponse<Void> use(@Valid @RequestBody TeamGroupUseRequest request) {
        teamGroupService.use(request.getId(), request.getUseYn());
        return SuccessResponse.ok();
    }
}
