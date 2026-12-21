package com.hr.auth.domain.user.service;

import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.exception.DuplicatedException;
import com.hr.core.data.repository.user.UserRepository;
import com.hr.auth.domain.user.dto.request.UserRequest;
import com.hr.auth.domain.user.dto.request.UserUpdateRequest;
import com.hr.auth.domain.user.dto.response.UserResponse;
import com.hr.auth.domain.user.dto.response.UserOptionResponse;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.model.entity.user.Team;
import com.hr.core.data.model.entity.user.TeamGroup;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 사용자 계정과 소속·권한 변경을 검증한다.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserAssignmentService userAssignmentService;
    private final PasswordEncoder passwordEncoder;

    /**
     * 사용자 선택 목록 조회
     */
    @Transactional(readOnly = true)
    public List<UserOptionResponse> options() {
        // 문의 담당자 선택에는 활성 사용자 ID와 이름만 제공한다.
        return userRepository.findByUseYnTrueOrderByUserNameAscIdAsc()
                .stream().map(UserOptionResponse::from).toList();
    }

    /**
     * 사용자 목록 조회
     */
    @Transactional(readOnly = true)
    public List<UserResponse> users(String loginId, String userName, Long teamId, Long groupId,
                                     Role roleType, Boolean useYn) {
        // 비밀번호를 담지 않는 응답 DTO로 검색 결과를 제한한다.
        return userRepository.search(loginId, userName, teamId, groupId, roleType, useYn)
                .stream().map(UserResponse::from).toList();
    }

    /**
     * 사용자 조회
     */
    @Transactional(readOnly = true)
    public UserResponse user(Long id) {
        // 존재하지 않는 계정은 조회 성공으로 취급하지 않는다.
        User user = userRepository.findById(id)
                .orElseThrow(DataNotFoundException::new);

        return UserResponse.from(user);
    }

    /**
     * 사용자 등록
     */
    @Transactional
    public void register(UserRequest request) {
        // DB UNIQUE 제약에 앞서 중복 로그인 ID를 업무 오류로 알린다.
        if (userRepository.existsByLoginId(request.getLoginId())) {
            throw new DuplicatedException("중복 로그인 ID");
        }

        // 팀과 그룹의 실제 소속 관계를 확인한다.
        Team team = userAssignmentService.team(request.getTeamId());
        TeamGroup group = userAssignmentService.group(team.getId(), request.getGroupId());

        // 비밀번호 원문은 저장하거나 응답으로 반환하지 않는다.
        User user = User.builder()
                .team(team)
                .teamGroup(group)
                .loginId(request.getLoginId())
                .password(passwordEncoder.encode(request.getPassword()))
                .userName(request.getUserName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .roleType(request.getRoleType())
                .leaderYn(request.isLeaderYn())
                .build();

        // 검증된 계정만 저장한다.
        userRepository.save(user);
    }

    /**
     * 사용자 수정
     */
    @Transactional
    public void update(Long id, UserUpdateRequest request) {
        // 없는 계정의 수정 요청은 거부한다.
        User user = userRepository.findById(id)
                .orElseThrow(DataNotFoundException::new);

        // 잘못된 팀·그룹 연결을 저장하지 않는다.
        Team team = userAssignmentService.team(request.getTeamId());
        TeamGroup group = userAssignmentService.group(team.getId(), request.getGroupId());

        // 로그인 ID와 비밀번호를 유지하면서 변경 가능한 계정 정보만 반영한다.
        user.update(team, group, request.getUserName(), request.getEmail(),
                request.getPhoneNumber(), request.getRoleType(), request.isLeaderYn());
    }

    /**
     * 사용자 사용 여부 변경
     */
    @Transactional
    public void use(Long id, boolean useYn) {
        // 없는 계정은 사용 상태를 변경할 수 없다.
        User user = userRepository.findById(id)
                .orElseThrow(DataNotFoundException::new);

        // 계정 삭제 대신 Entity의 사용 상태만 변경한다.
        user.changeUse(useYn);
    }

}
