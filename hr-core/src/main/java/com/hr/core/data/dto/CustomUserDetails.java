package com.hr.core.data.dto;

import com.hr.core.data.model.entity.user.Role;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 검증된 Access JWT의 사용자 식별 정보와 권한을 보관한다.
 */
@Getter
public class CustomUserDetails implements UserDetails {

    private final Long id;
    private final String loginId;
    private final String userName;
    private final Role roleType;

    /**
     * JWT 사용자 정보 구성
     */
    public CustomUserDetails(Long id, String loginId, String userName, Role roleType) {
        // 인증된 사용자 정보만 보관하고 토큰 형식에는 의존하지 않는다.
        this.id = id;
        this.loginId = loginId;
        this.userName = userName;
        this.roleType = roleType;
    }

    /**
     * 역할 권한 조회
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Controller의 @Secured가 사용하는 ROLE_ 접두어를 붙인다.
        return List.of(new SimpleGrantedAuthority("ROLE_" + roleType.name()));
    }

    /**
     * 비밀번호 조회
     */
    @Override
    public String getPassword() {
        // JWT에는 비밀번호나 비밀번호 해시를 저장하지 않는다.
        return null;
    }

    /**
     * 로그인 ID 조회
     */
    @Override
    public String getUsername() {
        return loginId;
    }

    /**
     * 사용자명 조회
     */
    public String getUserName() {
        return userName;
    }
}
