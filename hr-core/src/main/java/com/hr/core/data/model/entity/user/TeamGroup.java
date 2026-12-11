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
 * 팀 그룹 관리 Entity.
 */
@Entity
@Table(name = "TEAM_GROUP")
@Comment("팀 그룹 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TeamGroup extends GeneratedIdEntity {

    @Column(name = "TEAM_ID", nullable = false)
    @Comment("소속 팀 ID")
    private Long teamId;

    @Column(name = "GROUP_NAME", nullable = false, length = 100)
    @Comment("그룹명")
    private String groupName;

    @Column(name = "DESCRIPTION", length = 500)
    @Comment("그룹 설명")
    private String description;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private boolean useYn = true;

    @Builder
    public TeamGroup(Long teamId, String groupName, String description) {
        this.teamId = teamId;
        this.groupName = groupName;
        this.description = description;
    }

    /**
     * 팀 그룹 관리의 수정 가능한 정보를 변경한다.
     */
    public void update(Long teamId, String groupName, String description) {
        this.teamId = teamId;
        this.groupName = groupName;
        this.description = description;
    }

    /**
     * 사용 여부를 변경한다.
     */
    public void changeUse(boolean useYn) {
        this.useYn = useYn;
    }
}
