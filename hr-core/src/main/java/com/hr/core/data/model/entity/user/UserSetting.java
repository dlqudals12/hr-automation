package com.hr.core.data.model.entity.user;

import com.hr.core.data.model.entity.GeneratedIdEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

/**
 * 사용자별 화면 및 AI 기본 설정 Entity.
 */
@Entity
@Table(name = "USER_SETTING")
@Comment("사용자별 화면 및 AI 기본 설정")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserSetting extends GeneratedIdEntity {

    @Column(name = "USER_ID", nullable = false)
    @Comment("사용자 ID")
    private Long userId;

    @Column(name = "THEME", nullable = false, length = 20)
    @Comment("화면 테마")
    private String theme = "LIGHT";

    @Column(name = "AGENT_TYPE", length = 30)
    @Comment("기본 AI 에이전트 유형")
    private String agentType;

    @Column(name = "MODEL", length = 100)
    @Comment("기본 AI 모델")
    private String model;

    @Column(name = "REASONING_EFFORT", length = 30)
    @Comment("기본 추론 수준")
    private String reasoningEffort;

    @Builder
    public UserSetting(Long userId) {
        this.userId = userId;
    }

    /**
     * 사용자 화면과 AI 기본 설정을 변경한다.
     */
    public void update(String theme, String agentType, String model, String reasoningEffort) {
        this.theme = theme;
        this.agentType = agentType;
        this.model = model;
        this.reasoningEffort = reasoningEffort;
    }
}
