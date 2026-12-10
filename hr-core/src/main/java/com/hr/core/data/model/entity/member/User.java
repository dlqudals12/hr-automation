package com.hr.core.data.model.entity.member;

import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "user")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Column(name = "teamId")
    private Long teamId;

    @Column(name = "userId", nullable = false, unique = true, length = 20)
    private String userId;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "email", nullable = false, length = 200)
    private String email;

    @Column(name = "userName", nullable = false, length = 100)
    private String userName;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private Role role;

    @Column(name = "enabledYn", nullable = false)
    private boolean enabledYn = true;

    @Column(name = "lastLoginAt")
    private LocalDateTime lastLoginAt;

    @Builder
    public User(Long teamId, String userId, String password, String email, String userName, Role role) {
        this.teamId = teamId;
        this.userId = userId;
        this.password = password;
        this.email = email;
        this.userName = userName;
        this.role = role;
    }

    /**
     * 관리자 지정 회원 정보를 갱신한다.
     */
    public void update(Long teamId, String email, String userName, Role role, boolean enabledYn) {
        this.teamId = teamId;
        this.email = email;
        this.userName = userName;
        this.role = role;
        this.enabledYn = enabledYn;
    }

    /**
     * 마지막 로그인 일시를 기록한다.
     */
    public void recordLogin() {
        lastLoginAt = LocalDateTime.now();
    }
}
