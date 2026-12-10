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
@Table(name = "team")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Team extends BaseEntity {

    @Column(name = "teamName", nullable = false, length = 100)
    private String teamName;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "enabledYn", nullable = false)
    private boolean enabledYn = true;

    @Builder
    public Team(String teamName, String description) {
        this.teamName = teamName;
        this.description = description;
    }

    /**
     * 팀 정보를 변경한다.
     */
    public void update(String teamName, String description, boolean enabledYn) {
        this.teamName = teamName;
        this.description = description;
        this.enabledYn = enabledYn;
    }
}
