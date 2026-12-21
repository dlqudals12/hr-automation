package com.hr.core.data.repository.user;

import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.model.entity.user.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

/**
 * 로그인 ID로 사용자를 찾고 중복 여부를 확인하는 사용자 저장소다.
 */
public interface UserRepository extends JpaRepository<User, Long>, UserRepositoryCustom {
    Optional<User> findByLoginId(String loginId);
    boolean existsByLoginId(String loginId);
    boolean existsByRoleType(Role roleType);
    List<User> findByUseYnTrueOrderByUserNameAscIdAsc();
}
