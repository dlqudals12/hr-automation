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
@Table(name = "group_customer")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GroupCustomer extends BaseEntity {

    @Column(name = "groupId", nullable = false)
    private Long groupId;

    @Column(name = "customerId", nullable = false)
    private Long customerId;

    @Builder
    public GroupCustomer(Long groupId, Long customerId) {
        this.groupId = groupId;
        this.customerId = customerId;
    }
}
