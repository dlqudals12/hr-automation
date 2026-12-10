package com.hr.member.domain.user.service;

import com.hr.core.data.model.entity.member.User;
import com.hr.member.data.repository.team.TeamRepository;
import com.hr.member.data.repository.user.UserRepository;
import com.hr.member.domain.user.dto.request.UserRequest;
import com.hr.member.domain.user.dto.request.UserUpdateRequest;
import com.hr.member.domain.user.dto.response.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository users;
    private final TeamRepository teams;
    private final PasswordEncoder encoder;

    /**
     * 비밀번호 없이 회원 목록을 반환한다.
     */
    @Transactional(readOnly = true)
    public List<UserResponse> users() {
        return users.findAll().stream().map(UserResponse::from).toList();
    }

    /**
     * 중복 로그인 ID와 팀 존재를 확인하고 BCrypt 해시로 회원을 등록한다.
     */
    @Transactional
    public UserResponse register(UserRequest request) {
        // 로그인 ID는 DB에서도 UNIQUE로 보호하며, 이 검사는 사용자에게 명확한 오류를 제공한다.
        if (users.existsByUserId(request.getUserId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "중복 로그인 ID");
        }
        // 참조 무결성은 FK가 없으므로 저장 전에 서비스에서 검사한다.
        if (request.getTeamId() != null && !teams.existsById(request.getTeamId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "팀 없음");
        }

        User user = User.builder()
                .teamId(request.getTeamId())
                .userId(request.getUserId())
                .password(encoder.encode(request.getPassword()))
                .email(request.getEmail())
                .userName(request.getUserName())
                .role(request.getRole())
                .build();
        return UserResponse.from(users.save(user));
    }

    /**
     * 관리자 수정 시 로그인 ID와 비밀번호는 유지하고 회원의 팀·권한·활성 상태를 변경한다.
     */
    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        // FK 없는 스키마이므로 새 팀이 실제로 있는지 저장 전에 확인한다.
        if (request.getTeamId() != null && !teams.existsById(request.getTeamId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "팀 없음");
        }
        user.update(request.getTeamId(), request.getEmail(), request.getUserName(), request.getRole(), request.isEnabledYn());
        return UserResponse.from(user);
    }
}
