package com.hr.core.data.model.entity.customer;

import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "project_environment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProjectEnvironment extends BaseEntity {

    @Column(name = "projectId", nullable = false)
    private Long projectId;

    @Enumerated(EnumType.STRING)
    @Column(name = "environmentType", nullable = false, length = 30)
    private EnvironmentType environmentType;

    @Column(name = "branchName", length = 255)
    private String branchName;

    @Column(name = "enabledYn", nullable = false)
    private boolean enabledYn = true;

    @Builder
    public ProjectEnvironment(Long projectId, EnvironmentType environmentType, String branchName) {
        this.projectId = projectId;
        this.environmentType = environmentType;
        this.branchName = branchName;
    }

    /**
     * 환경 설정을 변경한다.
     */
    public void update(String branchName, boolean enabledYn) {
        this.branchName = branchName;
        this.enabledYn = enabledYn;
    }
}
