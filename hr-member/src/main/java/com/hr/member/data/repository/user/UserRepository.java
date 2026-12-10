package com.hr.member.data.repository.user;

import com.hr.core.data.model.entity.member.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 로그인 ID로 회원을 찾고 중복 여부를 확인하는 회원 저장소다.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUserId(String userId);
    boolean existsByUserId(String userId);
}
