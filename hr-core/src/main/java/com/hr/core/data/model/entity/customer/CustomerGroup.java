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
@Table(name = "customer_group")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerGroup extends BaseEntity {

    @Column(name = "teamId", nullable = false)
    private Long teamId;

    @Column(name = "groupName", nullable = false, length = 100)
    private String groupName;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "enabledYn", nullable = false)
    private boolean enabledYn = true;

    @Builder
    public CustomerGroup(Long teamId, String groupName, String description) {
        this.teamId = teamId;
        this.groupName = groupName;
        this.description = description;
    }

    /**
     * 그룹 정보를 변경한다.
     */
    public void update(String groupName, String description, boolean enabledYn) {
        this.groupName = groupName;
        this.description = description;
        this.enabledYn = enabledYn;
    }
}
