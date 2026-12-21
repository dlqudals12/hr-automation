package com.hr.core.data.model.entity.user;

import com.hr.core.data.model.entity.BaseEntity;
import com.hr.core.data.model.entity.agent.AgentType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.DynamicUpdate;

/**
 * 사용자별 화면 및 AI 기본 설정 Entity.
 */
@Entity
@Table(name = "USER_SETTING")
@Comment("사용자별 화면 및 AI 기본 설정")
@DynamicUpdate
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserSetting extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    @Comment("사용자 설정 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    @Comment("사용자 ID")
    private User user;

    @Column(name = "THEME", nullable = false, length = 20)
    @Comment("화면 테마")
    private String theme = "LIGHT";

    @Enumerated(EnumType.STRING)
    @Column(name = "AGENT_TYPE", length = 30)
    @Comment("기본 AI 에이전트 유형")
    private AgentType agentType = AgentType.CODEX;

    @Column(name = "MODEL", length = 100)
    @Comment("기본 AI 모델")
    private String model;

    @Column(name = "REASONING_EFFORT", length = 30)
    @Comment("기본 추론 수준")
    private String reasoningEffort;

    /**
     * 사용자 설정 생성
     */
    @Builder
    public UserSetting(User user) {
        this.user = user;
    }

    /**
     * 사용자 설정 수정
     */
    public void update(String theme, String model, String reasoningEffort) {
        // 화면과 모델 설정을 함께 갱신한다.
        this.theme = theme;
        this.model = model;
        this.reasoningEffort = reasoningEffort;
    }

    /**
     * 기본 Agent 변경
     */
    public void changeAgentType(AgentType agentType) {
        // Agent 화면은 기본 실행 유형만 변경한다.
        this.agentType = agentType;
    }
}
