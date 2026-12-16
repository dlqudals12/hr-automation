package com.hr.core.data.model.entity.user;

import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import com.hr.core.data.model.entity.BaseEntity;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * 내부 사용자 관리 Entity.
 */
@Entity
@Table(name = "`USER`")
@Comment("내부 사용자 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Id
    @Tsid
    @Column(name = "ID", nullable = false)
    @Comment("사용자 TSID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TEAM_ID", nullable = false)
    @Comment("소속 팀 ID")
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TEAM_GROUP_ID")
    @Comment("소속 그룹 ID")
    private TeamGroup teamGroup;

    @Column(name = "LOGIN_ID", nullable = false, length = 100)
    @Comment("로그인 ID")
    private String loginId;

    @Column(name = "PASSWORD", nullable = false, length = 255)
    @Comment("비밀번호 해시")
    private String password;

    @Column(name = "USER_NAME", nullable = false, length = 100)
    @Comment("사용자명")
    private String userName;

    @Column(name = "EMAIL", length = 255)
    @Comment("이메일")
    private String email;

    @Column(name = "PHONE_NUMBER", length = 30)
    @Comment("연락처")
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "ROLE_TYPE", nullable = false, length = 30)
    @Comment("시스템 권한 유형")
    private Role roleType;

    @Column(name = "LEADER_YN", nullable = false)
    @Comment("팀 리더 여부")
    private Boolean leaderYn = false;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn = true;

    /**
     * 사용자 생성
     */
    @Builder
    public User(Team team, TeamGroup teamGroup, String loginId, String password, String userName, String email, String phoneNumber, Role roleType, Boolean leaderYn) {
        this.team = team;
        this.teamGroup = teamGroup;
        this.loginId = loginId;
        this.password = password;
        this.userName = userName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.roleType = roleType;
        this.leaderYn = leaderYn == null ? false : leaderYn;
    }

    /**
     * 사용자 수정
     */
    public void update(Team team, TeamGroup teamGroup, String userName, String email, String phoneNumber, Role roleType, Boolean leaderYn) {
        this.team = team;
        this.teamGroup = teamGroup;
        this.userName = userName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.roleType = roleType;
        this.leaderYn = leaderYn;
    }

    /**
     * 사용자 사용 여부 변경
     */
    public void changeUse(Boolean useYn) {
        this.useYn = useYn;
    }
}
