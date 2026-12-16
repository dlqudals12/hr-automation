package com.hr.core.data.model.entity;

import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.global.util.AuthUtil;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@MappedSuperclass
@Getter
public abstract class BaseEntity {

    @Column(name = "CREATED_BY", nullable = false, updatable = false)
    @Comment("등록자")
    private String createdBy;

    @Column(name = "UPDATED_BY")
    @Comment("수정자")
    private String updatedBy;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    @Comment("등록일시")
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    @Comment("수정일시")
    private LocalDateTime updatedAt;

    /**
     * 등록 감사값 설정
     */
    @PrePersist
    protected void beforeInsert() {
        CustomUserDetails customUserDetails = AuthUtil.auth();
        String loginId = customUserDetails != null ? customUserDetails.getLoginId() : "system";

        // 등록 일시와 로그인 ID를 감사 정보로 남긴다.
        createdAt = LocalDateTime.now();
        createdBy = loginId;
    }

    /**
     * 수정 감사값 설정
     */
    @PreUpdate
    protected void beforeUpdate() {
        CustomUserDetails customUserDetails = AuthUtil.auth();
        String loginId = customUserDetails != null ? customUserDetails.getLoginId() : "system";
        // 실제 수정 시점에만 수정 감사 정보를 기록한다.
        updatedAt = LocalDateTime.now();
        updatedBy = loginId;
    }

}
