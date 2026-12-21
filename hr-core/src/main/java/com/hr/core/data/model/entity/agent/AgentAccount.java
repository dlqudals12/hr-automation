package com.hr.core.data.model.entity.agent;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import com.hr.core.data.model.entity.user.User;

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
import org.hibernate.annotations.Comment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 사용자가 등록한 Agent 계정과 인증 정보를 관리한다.
 */
@Entity
@Table(name = "AGENT_ACCOUNT")
@Comment("사용자별 AI 계정 및 인증 상태 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AgentAccount extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    @Comment("AI 계정 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    @Comment("계정 소유 사용자 ID")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "AGENT_TYPE", nullable = false, length = 30)
    @Comment("AI 에이전트 유형: CODEX, CLAUDE_CODE")
    private AgentType agentType;

    @Column(name = "ACCOUNT_NAME", nullable = false, length = 125)
    @Comment("계정 표시명")
    private String accountName;

    @Enumerated(EnumType.STRING)
    @Column(name = "ACCOUNT_SCOPE", nullable = false, length = 30)
    @Comment("계정 사용 범위: COMPANY(회사 공통), PERSONAL(개인)")
    private AgentAccountScope accountScope;

    @Column(name = "ACCOUNT_EMAIL", length = 255)
    @Comment("인증 계정 이메일")
    private String accountEmail;

    @Column(name = "ACCOUNT_PATH", nullable = false, length = 500)
    @Comment("계정별 인증 데이터 저장 경로")
    private String accountPath;

    @Column(name = "AUTH_TYPE", length = 30)
    @Comment("계정 인증 방식")
    private String authType;

    @Enumerated(EnumType.STRING)
    @Column(name = "AUTH_STATUS", nullable = false, length = 30)
    @Comment("계정 인증 상태")
    private AgentAuthStatus authStatus;

    @Column(name = "AUTHENTICATED_AT")
    @Comment("인증 완료 일시")
    private LocalDateTime authenticatedAt;

    @Column(name = "AUTH_CHECKED_AT")
    @Comment("마지막 인증 상태 확인 일시")
    private LocalDateTime authCheckedAt;

    @Column(name = "ACCESS_TOKEN", columnDefinition = "LONGTEXT")
    @Comment("암호화한 접근 토큰")
    private String accessToken;

    @Column(name = "ACCESS_TOKEN_AT")
    @Comment("접근 토큰 기록 일시")
    private LocalDateTime accessTokenAt;

    @Column(name = "REFRESH_TOKEN", columnDefinition = "LONGTEXT")
    @Comment("암호화한 갱신 토큰")
    private String refreshToken;

    @Column(name = "REFRESH_TOKEN_AT")
    @Comment("갱신 토큰 기록 일시")
    private LocalDateTime refreshTokenAt;

    @Column(name = "PRIMARY_USED_PERCENT", precision = 5, scale = 2)
    @Comment("기본 사용량 소진 비율")
    private BigDecimal primaryUsedPercent;

    @Column(name = "PRIMARY_RESET_AT")
    @Comment("기본 사용량 초기화 일시")
    private LocalDateTime primaryResetAt;

    @Column(name = "SECONDARY_USED_PERCENT", precision = 5, scale = 2)
    @Comment("추가 사용량 소진 비율")
    private BigDecimal secondaryUsedPercent;

    @Column(name = "SECONDARY_RESET_AT")
    @Comment("추가 사용량 초기화 일시")
    private LocalDateTime secondaryResetAt;

    @Column(name = "USAGE_CHECKED_AT")
    @Comment("마지막 사용량 조회 일시")
    private LocalDateTime usageCheckedAt;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn;

    /**
     * Agent 계정 생성
     */
    @Builder
    public AgentAccount(User user, AgentType agentType, String accountName, String accountPath,
                        AgentAccountScope accountScope) {
        this.user = user;
        this.agentType = agentType;
        this.accountName = accountName;
        this.accountPath = accountPath;
        this.accountScope = accountScope == null ? AgentAccountScope.PERSONAL : accountScope;
        this.authStatus = AgentAuthStatus.UNAUTHENTICATED;
        this.useYn = true;
    }

    /**
     * 계정 표시명과 사용 범위 수정
     */
    public void update(String accountName, AgentAccountScope accountScope) {
        // 등록한 계정의 표시명과 분석에서 사용할 범위를 갱신한다.
        this.accountName = accountName;
        this.accountScope = accountScope;
    }

    /**
     * 계정 사용 여부 변경
     */
    public void changeUse(boolean useYn) {
        this.useYn = useYn;
    }

    /**
     * 인증 시작
     */
    public void startAuthentication() {
        // 이전 인증 정보가 새 인증 진행 중에 사용되지 않게 한다.
        this.accessToken = null;
        this.accessTokenAt = null;
        this.refreshToken = null;
        this.refreshTokenAt = null;
        this.primaryUsedPercent = null;
        this.primaryResetAt = null;
        this.secondaryUsedPercent = null;
        this.secondaryResetAt = null;
        this.usageCheckedAt = null;
        this.authStatus = AgentAuthStatus.AUTHENTICATING;
        this.authCheckedAt = LocalDateTime.now();
    }

    /**
     * 인증 완료
     */
    public void completeAuthentication(String accountEmail, String authType, String accessToken,
                                       LocalDateTime accessTokenAt, String refreshToken, LocalDateTime refreshTokenAt) {
        this.accountEmail = accountEmail;
        this.authType = authType;
        this.accessToken = accessToken;
        this.accessTokenAt = accessTokenAt;
        this.refreshToken = refreshToken;
        this.refreshTokenAt = refreshTokenAt;
        this.authStatus = AgentAuthStatus.AUTHENTICATED;
        this.authenticatedAt = LocalDateTime.now();
        this.authCheckedAt = authenticatedAt;
    }

    /**
     * 인증 상태 변경
     */
    public void changeAuthStatus(AgentAuthStatus authStatus) {
        this.authStatus = authStatus;
        this.authCheckedAt = LocalDateTime.now();
    }

    /**
     * Agent 사용량 저장
     */
    public void recordUsage(BigDecimal primaryUsedPercent, LocalDateTime primaryResetAt,
                            BigDecimal secondaryUsedPercent, LocalDateTime secondaryResetAt,
                            LocalDateTime usageCheckedAt) {
        this.primaryUsedPercent = primaryUsedPercent;
        this.primaryResetAt = primaryResetAt;
        this.secondaryUsedPercent = secondaryUsedPercent;
        this.secondaryResetAt = secondaryResetAt;
        this.usageCheckedAt = usageCheckedAt;
    }

    /**
     * 인증 정보 삭제
     */
    public void clearAuthentication() {
        this.accountEmail = null;
        this.authType = null;
        this.accessToken = null;
        this.accessTokenAt = null;
        this.refreshToken = null;
        this.refreshTokenAt = null;
        this.primaryUsedPercent = null;
        this.primaryResetAt = null;
        this.secondaryUsedPercent = null;
        this.secondaryResetAt = null;
        this.usageCheckedAt = null;
        this.authenticatedAt = null;
        this.authStatus = AgentAuthStatus.UNAUTHENTICATED;
        this.authCheckedAt = LocalDateTime.now();
    }

}
