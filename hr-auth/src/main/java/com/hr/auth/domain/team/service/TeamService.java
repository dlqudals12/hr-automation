package com.hr.auth.domain.team.service;

import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.response.ResponseCode;
import com.hr.core.data.model.entity.user.Team;
import com.hr.auth.data.repository.team.TeamRepository;
import com.hr.auth.domain.team.dto.request.TeamRequest;
import com.hr.auth.domain.team.dto.request.TeamUpdateRequest;
import com.hr.auth.domain.team.dto.response.TeamResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 팀 관리의 조회와 변경을 한 트랜잭션 경계에서 처리한다.
 */
@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;

    /**
     * 검색 조건에 맞는 목록을 조회한다.
     */
    @Transactional(readOnly = true)
    public List<TeamResponse> teams(String teamName, Boolean useYn) {
        // 입력된 검색 조건만 적용하고 화면에 필요한 필드만 반환한다.
        return teamRepository.search(teamName, useYn).stream().map(TeamResponse::from).toList();
    }

    /**
     * 식별자로 상세 정보를 조회한다.
     */
    @Transactional(readOnly = true)
    public TeamResponse team(Long id) {
        // 없는 팀의 상세 조회는 404로 처리한다.
        Team team = teamRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        return TeamResponse.from(team);
    }

    /**
     * 새 정보를 등록한다.
     */
    @Transactional
    public void register(TeamRequest request) {
        // 팀 정보는 요청 필드로만 새 Entity를 만든다.
        Team team = Team.builder()
                .teamName(request.getTeamName())
                .description(request.getDescription())
                .build();

        // 검증을 마친 새 행을 저장한다.
        teamRepository.save(team);
    }

    /**
     * 기존 정보를 수정한다.
     */
    @Transactional
    public void update(Long id, TeamUpdateRequest request) {
        // 존재하는 팀만 수정한다.
        Team team = teamRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 식별자는 유지하고 관리자가 입력한 정보만 갱신한다.
        team.update(request.getTeamName(), request.getDescription());
    }

    /**
     * 사용 여부를 변경한다.
     */
    @Transactional
    public void use(Long id, boolean useYn) {
        // 존재하는 팀의 사용 상태만 변경한다.
        Team team = teamRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 물리 삭제 대신 사용 상태를 변경한다.
        team.changeUse(useYn);
    }


}
