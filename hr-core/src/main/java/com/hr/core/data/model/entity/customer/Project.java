package com.hr.core.data.model.entity.customer;

import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "project")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Project extends BaseEntity {

    @Column(name = "customerId", nullable = false)
    private Long customerId;

    @Column(name = "projectName", nullable = false, length = 200)
    private String projectName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "gitUrl", length = 1000)
    private String gitUrl;

    @Column(name = "enabledYn", nullable = false)
    private boolean enabledYn = true;

    @Builder
    public Project(Long customerId, String projectName, String description, String gitUrl) {
        this.customerId = customerId;
        this.projectName = projectName;
        this.description = description;
        this.gitUrl = gitUrl;
    }

    /**
     * 프로젝트 정보를 변경한다.
     */
    public void update(String projectName, String description, String gitUrl, boolean enabledYn) {
        this.projectName = projectName;
        this.description = description;
        this.gitUrl = gitUrl;
        this.enabledYn = enabledYn;
    }
}
