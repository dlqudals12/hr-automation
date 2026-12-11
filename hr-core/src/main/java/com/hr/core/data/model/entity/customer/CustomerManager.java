package com.hr.core.data.model.entity.customer;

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
 * 고객사 담당자 관리 Entity.
 */
@Entity
@Table(name = "CUSTOMER_MANAGER")
@Comment("고객사 담당자 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerManager extends GeneratedIdEntity {

    @Column(name = "CUSTOMER_ID", nullable = false)
    @Comment("소속 고객사 ID")
    private Long customerId;

    @Column(name = "EXTERNAL_PID", length = 100)
    @Comment("ITSM 외부 담당자 식별값")
    private String externalPid;

    @Column(name = "MANAGER_NAME", nullable = false, length = 100)
    @Comment("담당자명")
    private String managerName;

    @Column(name = "DEPARTMENT_NAME", length = 100)
    @Comment("부서명")
    private String departmentName;

    @Column(name = "POSITION_NAME", length = 100)
    @Comment("직급 및 직책")
    private String positionName;

    @Column(name = "EMAIL", length = 255)
    @Comment("이메일")
    private String email;

    @Column(name = "PHONE_NUMBER", length = 30)
    @Comment("연락처")
    private String phoneNumber;

    @Column(name = "DESCRIPTION", length = 500)
    @Comment("담당자 비고")
    private String description;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private boolean useYn = true;

    @Builder
    public CustomerManager(Long customerId, String externalPid, String managerName, String departmentName, String positionName, String email, String phoneNumber, String description) {
        this.customerId = customerId;
        this.externalPid = externalPid;
        this.managerName = managerName;
        this.departmentName = departmentName;
        this.positionName = positionName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.description = description;
    }

    /**
     * 고객사 담당자 관리의 수정 가능한 정보를 변경한다.
     */
    public void update(Long customerId, String externalPid, String managerName, String departmentName, String positionName, String email, String phoneNumber, String description) {
        this.customerId = customerId;
        this.externalPid = externalPid;
        this.managerName = managerName;
        this.departmentName = departmentName;
        this.positionName = positionName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.description = description;
    }

    /**
     * 사용 여부를 변경한다.
     */
    public void changeUse(boolean useYn) {
        this.useYn = useYn;
    }
}
