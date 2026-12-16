package com.hr.core.data.model.entity.project;

import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import com.hr.core.data.model.entity.customer.Customer;
import com.hr.core.data.model.entity.customer.CustomerManager;
import com.hr.core.data.model.entity.user.TeamGroup;
import com.hr.core.data.model.entity.user.User;

import com.hr.core.data.model.entity.IdGenerator;
import com.hr.core.data.model.entity.BaseEntity;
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
public class Project extends BaseEntity {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("프로젝트 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CUSTOMER_ID", nullable = false)
    @Comment("고객사 ID")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CUSTOMER_MANAGER_ID")
    @Comment("고객사 측 대표 담당자 ID")
    private CustomerManager customerManager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TEAM_GROUP_ID", nullable = false)
    @Comment("내부 담당 그룹 ID")
    private TeamGroup teamGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    @Comment("내부 주담당자 ID")
    private User user;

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
    private Boolean useYn = true;

    /**
     * 프로젝트 생성
     */
    @Builder
    public Project(Customer customer, CustomerManager customerManager, TeamGroup teamGroup, User user, String projectCode, String projectName, String description) {
        this.customer = customer;
        this.customerManager = customerManager;
        this.teamGroup = teamGroup;
        this.user = user;
        this.projectCode = projectCode;
        this.projectName = projectName;
        this.description = description;
    }

    /**
     * 프로젝트 수정
     */
    public void update(Customer customer, CustomerManager customerManager, TeamGroup teamGroup, User user,
                       String projectCode, String projectName, String description) {
        this.customer = customer;
        this.customerManager = customerManager;
        this.teamGroup = teamGroup;
        this.user = user;
        this.projectCode = projectCode;
        this.projectName = projectName;
        this.description = description;
    }

    /**
     * 프로젝트 사용 여부 변경
     */
    public void changeUse(Boolean useYn) {
        this.useYn = useYn;
    }

    /**
     * 식별자 할당
     */
    @PrePersist
    protected void assignId() {

        // 새 Entity에만 식별자를 부여한다.
        if (id == null) {
            id = IdGenerator.next();
        }
    }
}
