package com.hr.auth.domain.user.service;

import com.hr.core.data.model.entity.user.Team;
import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.response.ResponseCode;
import com.hr.auth.data.repository.group.TeamGroupRepository;
import com.hr.auth.data.repository.team.TeamRepository;
import com.hr.auth.data.repository.user.UserRepository;
import com.hr.auth.domain.user.dto.request.UserRequest;
import com.hr.auth.domain.user.dto.request.UserUpdateRequest;
import com.hr.auth.domain.user.dto.response.UserResponse;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.TeamGroup;
import com.hr.core.data.model.entity.user.User;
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
    private final TeamRepository teamRepository;
    private final TeamGroupRepository teamGroupRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 조건에 맞는 사용자 목록을 비밀번호 없이 반환한다.
     */
    @Transactional(readOnly = true)
    public List<UserResponse> users(String loginId, String userName, Long teamId, Long groupId,
                                     Role roleType, Boolean useYn) {
        // 비밀번호를 담지 않는 응답 DTO로 검색 결과를 제한한다.
        return userRepository.search(loginId, userName, teamId, groupId, roleType, useYn)
                .stream().map(UserResponse::from).toList();
    }

    /**
     * 사용자 상세 정보를 조회한다.
     */
    @Transactional(readOnly = true)
    public UserResponse user(Long id) {
        // 존재하지 않는 계정은 조회 성공으로 취급하지 않는다.
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        return UserResponse.from(user);
    }

    /**
     * 로그인 ID와 소속 관계를 확인한 뒤 암호화된 비밀번호로 등록한다.
     */
    @Transactional
    public void register(UserRequest request) {
        // DB UNIQUE 제약에 앞서 중복 로그인 ID를 업무 오류로 알린다.
        if (userRepository.existsByLoginId(request.getLoginId())) {
            throw new BusinessException(ResponseCode.CONFLICT, "중복 로그인 ID");
        }

        // 팀과 그룹의 실제 소속 관계를 확인한다.
        validateAssignment(request.getTeamId(), request.getGroupId());

        // 비밀번호 원문은 저장하거나 응답으로 반환하지 않는다.
        User user = User.builder()
                .teamId(request.getTeamId())
                .groupId(request.getGroupId())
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
     * 계정 식별자와 비밀번호를 유지하며 사용자 정보를 수정한다.
     */
    @Transactional
    public void update(Long id, UserUpdateRequest request) {
        // 없는 계정의 수정 요청은 거부한다.
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 잘못된 팀·그룹 연결을 저장하지 않는다.
        validateAssignment(request.getTeamId(), request.getGroupId());

        // 로그인 ID와 비밀번호를 유지하면서 변경 가능한 계정 정보만 반영한다.
        user.update(request.getTeamId(), request.getGroupId(), request.getUserName(), request.getEmail(),
                request.getPhoneNumber(), request.getRoleType(), request.isLeaderYn());
    }

    /**
     * 사용자 사용 여부를 변경한다.
     */
    @Transactional
    public void use(Long id, boolean useYn) {
        // 없는 계정은 사용 상태를 변경할 수 없다.
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 계정 삭제 대신 Entity의 사용 상태만 변경한다.
        user.changeUse(useYn);
    }

    /**
     * 팀과 그룹이 모두 사용 중이며 같은 소속인지 검증한다.
     */
    private void validateAssignment(Long teamId, Long groupId) {
        // 사용 중인 팀에만 사용자를 소속시킨다.
        if (teamId == null || teamRepository.findById(teamId).filter(Team::isUseYn).isEmpty()) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "사용 가능한 팀 없음");
        }

        // 선택하지 않은 그룹은 필수 소속으로 강제하지 않는다.
        if (groupId != null) {
            // 그룹이 없으면 소속 관계를 확인할 수 없다.
            TeamGroup group = teamGroupRepository.findById(groupId)
                    .orElseThrow(() -> new BusinessException(ResponseCode.BAD_REQUEST, "그룹 없음"));

            // 중지된 그룹이나 다른 팀의 그룹은 연결하지 않는다.
            if (!group.isUseYn() || !group.getTeamId().equals(teamId)) {
                throw new BusinessException(ResponseCode.BAD_REQUEST, "팀과 그룹 불일치");
            }
        }
    }
}
