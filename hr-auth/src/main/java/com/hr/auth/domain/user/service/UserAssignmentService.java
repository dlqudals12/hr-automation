package com.hr.auth.domain.user.service;

import com.hr.core.global.exception.BadRequestException;
import com.hr.core.data.repository.group.TeamGroupRepository;
import com.hr.core.data.repository.team.TeamRepository;
import com.hr.core.data.repository.user.UserRepository;
import com.hr.core.data.model.entity.user.Team;
import com.hr.core.data.model.entity.user.TeamGroup;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.global.contract.ProjectAssignmentAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 사용자 소속과 프로젝트 담당자 배정의 공통 업무 검증을 담당한다.
 */
@Service
@RequiredArgsConstructor
public class UserAssignmentService implements ProjectAssignmentAccess {
    private final TeamRepository teamRepository;
    private final TeamGroupRepository teamGroupRepository;
    private final UserRepository userRepository;

    /**
     * 사용자 소속 검증
     */
    @Transactional(readOnly = true)
    public void validateUserAssignment(Long teamId, Long groupId) {
        // 활성 팀만 사용자 소속으로 지정한다.
        if (teamId == null || teamRepository.findById(teamId).filter(Team::getUseYn).isEmpty()) {
            throw new BadRequestException("사용 가능한 팀 없음");
        }

        // 그룹은 선택값이므로 없으면 팀만 검증한다.
        if (groupId == null) {
            return;
        }

        // 활성 팀에 속하는 활성 그룹만 연결한다.
        TeamGroup group = teamGroupRepository.findById(groupId)
                .orElseThrow(() -> new BadRequestException("그룹 없음"));

        if (!group.getUseYn() || !group.getTeam().getId().equals(teamId)) {
            throw new BadRequestException("팀과 그룹 불일치");
        }
    }

    /**
     * 사용 가능한 팀 조회
     */
    @Transactional(readOnly = true)
    public Team team(Long teamId) {
        // 사용자 소속에는 사용 중인 팀만 연결한다.
        return teamRepository.findById(teamId).filter(Team::getUseYn)
                .orElseThrow(() -> new BadRequestException("사용 가능한 팀 없음"));
    }

    /**
     * 사용 가능한 그룹 조회
     */
    @Transactional(readOnly = true)
    public TeamGroup group(Long teamId, Long groupId) {
        // 그룹을 선택하지 않은 사용자는 팀에만 소속된다.
        if (groupId == null) {
            return null;
        }

        // 선택한 그룹의 사용 여부와 팀 소속을 확인한다.
        TeamGroup group = teamGroupRepository.findById(groupId)
                .orElseThrow(() -> new BadRequestException("그룹 없음"));

        if (!group.getUseYn() || !group.getTeam().getId().equals(teamId)) {
            throw new BadRequestException("팀과 그룹 불일치");
        }

        return group;
    }

    /**
     * 프로젝트 담당자 검증
     */
    @Override
    @Transactional(readOnly = true)
    public User validateProjectAssignee(Long groupId, Long userId) {
        // 프로젝트 담당 그룹과 상위 팀을 확인한다.
        TeamGroup group = teamGroupRepository.findById(groupId)
                .orElseThrow(() -> new BadRequestException("그룹 없음"));

        if (!group.getUseYn()) {
            throw new BadRequestException("사용 중지된 그룹");
        }

        // 기존 계정 소속 검증을 재사용한다.
        validateUserAssignment(group.getTeam().getId(), groupId);

        // 사용자 조회와 소속 일치 판단은 서비스가 수행한다.
        User assignee = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("사용자 없음"));

        if (!assignee.getUseYn() || assignee.getTeamGroup() == null
                || !groupId.equals(assignee.getTeamGroup().getId())
                || !group.getTeam().getId().equals(assignee.getTeam().getId())) {
            throw new BadRequestException("담당자의 그룹 불일치");
        }

        return assignee;
    }
}
