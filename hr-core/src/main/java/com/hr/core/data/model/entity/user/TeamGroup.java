package com.hr.core.data.model.entity.user;

import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import com.hr.core.data.model.entity.IdGenerator;
import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

/**
 * 팀 그룹 관리 Entity.
 */
@Entity
@Table(name = "TEAM_GROUP")
@Comment("팀 그룹 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TeamGroup extends BaseEntity {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("그룹 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TEAM_ID", nullable = false)
    @Comment("소속 팀 ID")
    private Team team;

    @Column(name = "GROUP_NAME", nullable = false, length = 100)
    @Comment("그룹명")
    private String groupName;

    @Column(name = "DESCRIPTION", length = 500)
    @Comment("그룹 설명")
    private String description;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn = true;

    /**
     * 팀 그룹 생성
     */
    @Builder
    public TeamGroup(Team team, String groupName, String description) {
        this.team = team;
        this.groupName = groupName;
        this.description = description;
    }

    /**
     * 팀 그룹 수정
     */
    public void update(Team team, String groupName, String description) {
        this.team = team;
        this.groupName = groupName;
        this.description = description;
    }

    /**
     * 팀 그룹 사용 여부 변경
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
