package com.hr.auth.domain.team.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.auth.domain.team.service.TeamService;
import com.hr.auth.domain.team.dto.request.TeamRequest;
import com.hr.auth.domain.team.dto.request.TeamUpdateRequest;
import com.hr.auth.domain.team.dto.request.TeamUseRequest;
import com.hr.auth.domain.team.dto.response.TeamResponse;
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
 * 팀 관리 요청을 Service로 전달한다.
 */
@Tag(name = "팀 관리")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    /**
     * 팀 목록 조회
     */
    @Operation(summary = "팀 관리 목록 검색")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = TeamResponse.class)))
    @Secured("ROLE_ADMIN")
    @GetMapping("/teams")
    public SuccessResponse<List<TeamResponse>> teams(@RequestParam(name = "teamName", required = false) String teamName, @RequestParam(name = "useYn", required = false) Boolean useYn) {
        return SuccessResponse.of(teamService.teams(teamName, useYn));
    }

    /**
     * 팀 조회
     */
    @Operation(summary = "팀 관리 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(schema = @Schema(implementation = TeamResponse.class)))
    @Secured("ROLE_ADMIN")
    @GetMapping("/teams/{id}")
    public SuccessResponse<TeamResponse> team(@PathVariable(name = "id") Long id) {
        return SuccessResponse.of(teamService.team(id));
    }

    /**
     * 팀 등록
     */
    @Operation(summary = "팀 관리 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공")
    @Secured("ROLE_ADMIN")
    @PostMapping("/teams")
    public SuccessResponse<Void> register(@Valid @RequestBody TeamRequest request) {
        teamService.register(request);
        return SuccessResponse.ok();
    }

    /**
     * 팀 수정
     */
    @Operation(summary = "팀 관리 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @Secured("ROLE_ADMIN")
    @PutMapping("/teams")
    public SuccessResponse<Void> update(@Valid @RequestBody TeamUpdateRequest request) {
        teamService.update(request.getId(), request);
        return SuccessResponse.ok();
    }

    /**
     * 팀 사용 여부 변경
     */
    @Operation(summary = "팀 관리 사용 여부 변경")
    @ApiResponse(responseCode = "200", description = "변경 성공")
    @Secured("ROLE_ADMIN")
    @PatchMapping("/teams/use")
    public SuccessResponse<Void> use(@Valid @RequestBody TeamUseRequest request) {
        teamService.use(request.getId(), request.getUseYn());
        return SuccessResponse.ok();
    }
}
