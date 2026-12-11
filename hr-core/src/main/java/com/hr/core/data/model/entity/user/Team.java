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
 * 팀 관리 Entity.
 */
@Entity
@Table(name = "TEAM")
@Comment("팀 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Team extends GeneratedIdEntity {

    @Column(name = "TEAM_NAME", nullable = false, length = 100)
    @Comment("팀명")
    private String teamName;

    @Column(name = "DESCRIPTION", length = 500)
    @Comment("팀 설명")
    private String description;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private boolean useYn = true;

    @Builder
    public Team(String teamName, String description) {
        this.teamName = teamName;
        this.description = description;
    }

    /**
     * 팀 관리의 수정 가능한 정보를 변경한다.
     */
    public void update(String teamName, String description) {
        this.teamName = teamName;
        this.description = description;
    }

    /**
     * 사용 여부를 변경한다.
     */
    public void changeUse(boolean useYn) {
        this.useYn = useYn;
    }
}
