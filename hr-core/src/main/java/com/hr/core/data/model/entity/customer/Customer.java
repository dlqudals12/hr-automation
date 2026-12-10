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
@Table(name = "customer")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Customer extends BaseEntity {

    @Column(name = "externalId", length = 100)
    private String externalId;

    @Column(name = "customerCode", nullable = false, length = 50)
    private String customerCode;

    @Column(name = "customerName", nullable = false, length = 200)
    private String customerName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "enabledYn", nullable = false)
    private boolean enabledYn = true;

    @Builder
    public Customer(String externalId, String customerCode, String customerName, String description) {
        this.externalId = externalId;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.description = description;
    }

    /**
     * 고객사 정보를 변경한다.
     */
    public void update(String externalId, String customerName, String description, boolean enabledYn) {
        this.externalId = externalId;
        this.customerName = customerName;
        this.description = description;
        this.enabledYn = enabledYn;
    }
}
