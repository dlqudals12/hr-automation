package com.hr.core.data.model.entity.user;

import com.hr.core.data.model.entity.IdGenerator;
import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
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
public class Team extends BaseEntity {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("팀 ID")
    private Long id;

    @Column(name = "TEAM_NAME", nullable = false, length = 100)
    @Comment("팀명")
    private String teamName;

    @Column(name = "DESCRIPTION", length = 500)
    @Comment("팀 설명")
    private String description;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn = true;

    /**
     * 팀 생성
     */
    @Builder
    public Team(String teamName, String description) {
        this.teamName = teamName;
        this.description = description;
    }

    /**
     * 팀 수정
     */
    public void update(String teamName, String description) {
        this.teamName = teamName;
        this.description = description;
    }

    /**
     * 팀 사용 여부 변경
     */
    public void changeUse(Boolean useYn) {
        this.useYn = useYn;
    }

    /**
     * 식별자 할당
     */
    @PrePersist
    protected void assignId() {

        // 새 Entity에만 식별자를 부여한다.
        if (id == null) {
            id = IdGenerator.next();
        }
    }
}
