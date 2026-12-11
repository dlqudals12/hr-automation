package com.hr.core.data.model.entity.project;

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
 * 프로젝트 관리 Entity.
 */
@Entity
@Table(name = "PROJECT")
@Comment("프로젝트 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Project extends GeneratedIdEntity {

    @Column(name = "CUSTOMER_ID", nullable = false)
    @Comment("고객사 ID")
    private Long customerId;

    @Column(name = "CUSTOMER_MANAGER_ID")
    @Comment("고객사 측 대표 담당자 ID")
    private Long customerManagerId;

    @Column(name = "GROUP_ID", nullable = false)
    @Comment("내부 담당 그룹 ID")
    private Long groupId;

    @Column(name = "USER_ID", nullable = false)
    @Comment("내부 주담당자 ID")
    private Long userId;

    @Column(name = "PROJECT_CODE", length = 100)
    @Comment("프로젝트 코드")
    private String projectCode;

    @Column(name = "PROJECT_NAME", nullable = false, length = 200)
    @Comment("프로젝트명")
    private String projectName;

    @Column(name = "DESCRIPTION", length = 500)
    @Comment("프로젝트 설명")
    private String description;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private boolean useYn = true;

    @Builder
    public Project(Long customerId, Long customerManagerId, Long groupId, Long userId, String projectCode, String projectName, String description) {
        this.customerId = customerId;
        this.customerManagerId = customerManagerId;
        this.groupId = groupId;
        this.userId = userId;
        this.projectCode = projectCode;
        this.projectName = projectName;
        this.description = description;
    }

    /**
     * 프로젝트 관리의 수정 가능한 정보를 변경한다.
     */
    public void update(Long customerId, Long customerManagerId, Long groupId, Long userId,
                       String projectCode, String projectName, String description) {
        this.customerId = customerId;
        this.customerManagerId = customerManagerId;
        this.groupId = groupId;
        this.userId = userId;
        this.projectCode = projectCode;
        this.projectName = projectName;
        this.description = description;
    }

    /**
     * 사용 여부를 변경한다.
     */
    public void changeUse(boolean useYn) {
        this.useYn = useYn;
    }
}
