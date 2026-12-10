package com.hr.member.domain.team.controller;

import com.hr.member.domain.team.dto.request.TeamRequest;
import com.hr.member.domain.team.dto.request.TeamUpdateRequest;
import com.hr.member.domain.team.dto.response.TeamResponse;
import com.hr.member.domain.team.service.TeamService;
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

@Tag(name = "팀", description = "팀 API")
@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teams;

    /**
     * 팀 목록을 반환한다.
     */
    @Operation(summary = "팀 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping
    public List<TeamResponse> teams() {
        return teams.teams();
    }

    /**
     * 팀을 등록한다.
     */
    @Operation(summary = "팀을 등록한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PostMapping
    public TeamResponse register(@Valid @RequestBody TeamRequest request) {
        return teams.register(request);
    }

    /**
     * 관리자의 팀 수정 요청을 처리한다.
     */
    @Operation(summary = "관리자의 팀 수정 요청을 처리한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PutMapping("/{id}")
    public TeamResponse update(@PathVariable Long id, @Valid @RequestBody TeamUpdateRequest request) {
        return teams.update(id, request);
    }
}
