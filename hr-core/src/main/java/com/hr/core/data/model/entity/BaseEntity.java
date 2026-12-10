package com.hr.core.data.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;
import com.hr.core.global.util.AuthUtil;

import java.time.LocalDateTime;

@MappedSuperclass
@Getter
public abstract class BaseEntity {

    @Id
    private Long id;

    @Column(name = "createdBy", nullable = false, updatable = false)
    private String createdBy;

    @Column(name = "updatedBy", nullable = false)
    private String updatedBy;

    @Column(name = "createdAt", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updatedAt", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 신규 엔티티의 식별자와 감사 정보를 채운다.
     */
    @PrePersist
    protected void beforeInsert() {
        if (id == null) id = IdGenerator.next();
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        createdBy = AuthUtil.currentLoginId();
        updatedBy = createdBy;
    }

    /**
     * 변경 감사 정보를 갱신한다.
     */
    @PreUpdate
    protected void beforeUpdate() {
        updatedAt = LocalDateTime.now();
        updatedBy = AuthUtil.currentLoginId();
    }

}
