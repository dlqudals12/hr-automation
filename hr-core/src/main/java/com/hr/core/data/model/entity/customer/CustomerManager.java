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
@Table(name = "customer_manager")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerManager extends BaseEntity {

    @Column(name = "customerId", nullable = false)
    private Long customerId;

    @Column(name = "userId", nullable = false)
    private Long userId;

    @Builder
    public CustomerManager(Long customerId, Long userId) {
        this.customerId = customerId;
        this.userId = userId;
    }

    /**
     * 주담당자를 변경한다.
     */
    public void assign(Long userId) {
        this.userId = userId;
    }
}
