package com.hr.auth.domain.group.service;

import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.response.ResponseCode;
import com.hr.core.data.model.entity.user.TeamGroup;
import com.hr.auth.data.repository.group.TeamGroupRepository;
import com.hr.auth.data.repository.team.TeamRepository;
import com.hr.auth.domain.group.dto.request.TeamGroupRequest;
import com.hr.auth.domain.group.dto.request.TeamGroupUpdateRequest;
import com.hr.auth.domain.group.dto.response.TeamGroupResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 팀 그룹 관리의 조회와 변경을 한 트랜잭션 경계에서 처리한다.
 */
@Service
@RequiredArgsConstructor
public class TeamGroupService {

    private final TeamGroupRepository teamGroupRepository;
    private final TeamRepository teamRepository;

    /**
     * 검색 조건에 맞는 목록을 조회한다.
     */
    @Transactional(readOnly = true)
    public List<TeamGroupResponse> groups(Long teamId, String groupName, Boolean useYn) {
        // 입력된 조건으로 그룹을 검색하고 화면용 필드만 반환한다.
        return teamGroupRepository.search(teamId, groupName, useYn).stream().map(TeamGroupResponse::from).toList();
    }

    /**
     * 식별자로 상세 정보를 조회한다.
     */
    @Transactional(readOnly = true)
    public TeamGroupResponse group(Long id) {
        // 없는 그룹의 상세 조회는 404로 처리한다.
        TeamGroup teamGroup = teamGroupRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        return TeamGroupResponse.from(teamGroup);
    }

    /**
     * 새 정보를 등록한다.
     */
    @Transactional
    public void register(Long teamId, TeamGroupRequest request) {
        // 활성 팀에만 그룹을 등록한다.
        validateTeam(teamId);

        // 같은 팀 안에서 그룹명 중복을 막는다.
        validateName(teamId, request.getGroupName(), null);

        // 등록할 그룹을 검증된 팀에 연결한다.
        TeamGroup teamGroup = TeamGroup.builder()
                .teamId(teamId)
                .groupName(request.getGroupName())
                .description(request.getDescription())
                .build();

        // 검증을 마친 새 행을 저장한다.
        teamGroupRepository.save(teamGroup);
    }

    /**
     * 기존 정보를 수정한다.
     */
    @Transactional
    public void update(Long id, TeamGroupUpdateRequest request) {
        // 없는 그룹은 수정하지 않는다.
        TeamGroup teamGroup = teamGroupRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 소속 팀 안에서 그룹명 중복을 막는다.
        validateName(teamGroup.getTeamId(), request.getGroupName(), teamGroup);

        // 소속 팀을 유지하고 그룹 정보만 갱신한다.
        teamGroup.update(teamGroup.getTeamId(), request.getGroupName(), request.getDescription());
    }

    /**
     * 사용 여부를 변경한다.
     */
    @Transactional
    public void use(Long id, boolean useYn) {
        // 없는 그룹의 사용 상태는 변경할 수 없다.
        TeamGroup teamGroup = teamGroupRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 물리 삭제 대신 사용 상태를 변경한다.
        teamGroup.changeUse(useYn);
    }

    /**
     * 소속 팀의 사용 상태를 확인한다.
     */
    private void validateTeam(Long teamId) {
        // 사용 중지된 팀에는 새 그룹을 연결하지 않는다.
        if (teamRepository.findById(teamId).filter(team -> team.isUseYn()).isEmpty()) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "사용 가능한 팀 없음");
        }
    }

    /**
     * 같은 팀의 그룹명 중복을 확인한다.
     */
    private void validateName(Long teamId, String name, TeamGroup current) {
        // 현재 그룹의 이름을 유지하는 수정은 중복이 아니다.
        if (current != null && current.getGroupName().equals(name)) {
            return;
        }

        // 같은 팀에 이미 쓰이는 이름을 등록하지 않는다.
        if (teamGroupRepository.existsByTeamIdAndGroupName(teamId, name)) {
            throw new BusinessException(ResponseCode.CONFLICT, "중복 그룹명");
        }
    }

}
