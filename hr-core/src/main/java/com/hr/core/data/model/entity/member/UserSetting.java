package com.hr.core.data.model.entity.member;

import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_setting")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserSetting extends BaseEntity {

    @Column(name = "userId", nullable = false, unique = true)
    private Long userId;

    @Column(name = "theme", nullable = false, length = 20)
    private String theme = "LIGHT";

    @Column(name = "agentType", length = 30)
    private String agentType;

    @Column(name = "model", length = 100)
    private String model;

    @Column(name = "reasoningEffort", length = 30)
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
