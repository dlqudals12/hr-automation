package com.hr.member.domain.team.service;

import com.hr.core.data.model.entity.member.Team;
import com.hr.member.data.repository.team.TeamRepository;
import com.hr.member.domain.team.dto.request.TeamRequest;
import com.hr.member.domain.team.dto.request.TeamUpdateRequest;
import com.hr.member.domain.team.dto.response.TeamResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teams;

    /**
     * 팀 목록을 응답 DTO로 변환한다.
     */
    @Transactional(readOnly = true)
    public List<TeamResponse> teams() {
        return teams.findAll().stream().map(TeamResponse::from).toList();
    }

    /**
     * 신규 팀의 기본 사용 상태를 활성으로 저장한다.
     */
    @Transactional
    public TeamResponse register(TeamRequest request) {
        Team team = Team.builder()
                .teamName(request.getTeamName())
                .description(request.getDescription())
                .build();
        return TeamResponse.from(teams.save(team));
    }

    /**
     * 팀의 표시 정보와 사용 여부를 변경한다.
     */
    @Transactional
    public TeamResponse update(Long id, TeamUpdateRequest request) {
        Team team = teams.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        team.update(request.getTeamName(), request.getDescription(), request.isEnabledYn());
        return TeamResponse.from(team);
    }
}
