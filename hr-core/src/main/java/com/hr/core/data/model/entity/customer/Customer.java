package com.hr.core.data.model.entity.customer;

import com.hr.core.data.model.entity.BaseEntity;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

/**
 * 고객사 관리 Entity.
 */
@Entity
@Table(name = "CUSTOMER")
@Comment("고객사 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Customer extends BaseEntity {

    @Id
    @Tsid
    @Column(name = "ID", nullable = false)
    @Comment("고객사 TSID")
    private Long id;

    @Column(name = "CUSTOMER_CODE", length = 100)
    @Comment("고객사 코드")
    private String customerCode;

    @Column(name = "CUSTOMER_NAME", nullable = false, length = 200)
    @Comment("고객사명")
    private String customerName;

    @Column(name = "DESCRIPTION", length = 500)
    @Comment("고객사 설명")
    private String description;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private boolean useYn = true;

    @Builder
    public Customer(String customerCode, String customerName, String description) {
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.description = description;
    }

    /**
     * 고객사 관리의 수정 가능한 정보를 변경한다.
     */
    public void update(String customerCode, String customerName, String description) {
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.description = description;
    }

    /**
     * 사용 여부를 변경한다.
     */
    public void changeUse(boolean useYn) {
        this.useYn = useYn;
    }
}
