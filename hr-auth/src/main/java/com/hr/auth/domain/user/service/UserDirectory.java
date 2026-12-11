package com.hr.auth.domain.user.service;

import com.hr.core.data.model.entity.user.Team;
import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.response.ResponseCode;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.core.global.contract.ProjectAssignmentAccess;
import com.hr.auth.data.repository.team.TeamRepository;
import com.hr.auth.data.repository.group.TeamGroupRepository;
import com.hr.auth.data.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 인증 사용자와 프로젝트 담당자의 소속 정보를 다른 업무 모듈에 제공한다.
 */
@Service
@RequiredArgsConstructor
public class UserDirectory implements ActorDirectory, ProjectAssignmentAccess {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TeamGroupRepository teamGroupRepository;

    /**
     * 활성 로그인 사용자을 확인한다.
     */
    private User user(String loginId) {
        // 인증 정보에 대응하는 계정이 없으면 접근을 거부한다.
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new BusinessException(ResponseCode.UNAUTHORIZED));

        // 사용 중지된 계정은 토큰이 남아 있어도 접근하지 못한다.
        if (!user.isUseYn()) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED);
        }

        return user;
    }

    /**
     * 로그인 ID의 PK를 반환한다.
     */
    @Override
    public Long userId(String loginId) {
        // 활성 계정 검증을 거친 PK만 반환한다.
        return user(loginId).getId();
    }

    /**
     * 로그인 ID의 팀 PK를 반환한다.
     */
    @Override
    public Long teamId(String loginId) {
        // 활성 계정의 현재 팀 소속을 사용한다.
        return user(loginId).getTeamId();
    }

    /**
     * 사용자 PK로 팀을 확인한다.
     */
    @Override
    public Long teamIdByUserId(Long userId) {
        // 중지 계정은 프로젝트 담당자로 선택할 수 없다.
        return userRepository.findById(userId).filter(User::isUseYn)
                .orElseThrow(() -> new BusinessException(ResponseCode.BAD_REQUEST, "활성 사용자 없음")).getTeamId();
    }

    /**
     * 그룹에 연결할 활성 팀이 있는지 확인한다.
     */
    @Override
    public boolean teamExists(Long teamId) {
        // 그룹 연결 대상에는 사용 중인 팀만 허용한다.
        return teamRepository.findById(teamId)
                .map(Team::isUseYn).orElse(false);
    }

    /**
     * 관리자 여부를 확인한다.
     */
    @Override
    public boolean isAdmin(String loginId) {
        // 현재 활성 계정의 권한만 관리자 판정에 사용한다.
        return user(loginId).getRoleType() == Role.ADMIN;
    }

    /**
     * 프로젝트의 내부 담당자와 그룹 소속 관계를 검증한다.
     */
    @Override
    public void validateProjectAssignee(Long groupId, Long userId) {
        // 지정된 담당 그룹이 실제로 존재해야 한다.
        var group = teamGroupRepository.findById(groupId)
                .orElseThrow(() -> new BusinessException(ResponseCode.BAD_REQUEST, "그룹 없음"));

        // 중지된 그룹에는 담당자를 배정하지 않는다.
        if (!group.isUseYn()) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "사용 중지된 그룹");
        }

        // 담당 그룹의 상위 팀도 활성 상태여야 한다.
        if (teamRepository.findById(group.getTeamId()).filter(Team::isUseYn).isEmpty()) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "사용 가능한 팀 없음");
        }

        // 배정 대상 계정이 없으면 소속 관계를 검사할 수 없다.
        var assignee = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.BAD_REQUEST, "사용자 없음"));

        // 사용자와 담당 그룹은 같은 활성 팀·그룹에 속해야 한다.
        if (!assignee.isUseYn() || !groupId.equals(assignee.getGroupId())
                || !group.getTeamId().equals(assignee.getTeamId())) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "담당자의 그룹 불일치");
        }
    }
}
