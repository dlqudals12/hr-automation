package com.hr.member.domain.user.service;

import com.hr.core.data.model.entity.member.Role;
import com.hr.core.data.model.entity.member.User;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.member.data.repository.team.TeamRepository;
import com.hr.member.data.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class MemberDirectory implements ActorDirectory {

    private final UserRepository users;
    private final TeamRepository teams;

    /**
     * 활성 로그인 회원을 확인한다.
     */
    private User user(String loginId) {
        User user = users.findByUserId(loginId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (!user.isEnabledYn()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return user;
    }

    /**
     * 로그인 ID의 PK를 반환한다.
     */
    @Override
    public Long userId(String loginId) {
        return user(loginId).getId();
    }

    /**
     * 로그인 ID의 팀 PK를 반환한다.
     */
    @Override
    public Long teamId(String loginId) {
        return user(loginId).getTeamId();
    }

    /**
     * 회원 PK로 팀을 확인한다.
     */
    @Override
    public Long teamIdByUserId(Long userId) {
        return users.findById(userId).filter(User::isEnabledYn)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "활성 회원 없음")).getTeamId();
    }

    /**
     * 그룹에 연결할 활성 팀이 있는지 확인한다.
     */
    @Override
    public boolean teamExists(Long teamId) {
        return teams.findById(teamId).map(team -> team.isEnabledYn()).orElse(false);
    }

    /**
     * 관리자 여부를 확인한다.
     */
    @Override
    public boolean admin(String loginId) {
        return user(loginId).getRole() == Role.ADMIN;
    }
}
