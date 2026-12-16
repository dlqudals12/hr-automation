package com.hr.auth.domain.user.service;

import com.hr.core.data.repository.user.UserRepository;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.core.global.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 다른 업무 모듈에 활성 로그인 사용자를 제공한다.
 */
@Service
@RequiredArgsConstructor
public class UserDirectory implements ActorDirectory {

    private final UserRepository userRepository;

    /**
     * 사용자 조회
     */
    @Override
    public User user(String loginId) {
        // 로그인 ID에 대응하는 활성 계정만 업무에 사용한다.
        return userRepository.findByLoginId(loginId)
                .filter(User::getUseYn)
                .orElseThrow(UnauthorizedException::new);
    }
}
