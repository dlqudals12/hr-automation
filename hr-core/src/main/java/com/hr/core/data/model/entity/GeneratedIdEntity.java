package com.hr.core.data.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import org.hibernate.annotations.Comment;

/**
 * TSID 대상이 아닌 Entity의 기존 애플리케이션 PK를 생성한다.
 */
@Getter
@MappedSuperclass
public abstract class GeneratedIdEntity extends BaseEntity {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("식별자")
    private Long id;

    /**
     * 새 행에만 기존 ID 생성 방식을 적용한다.
     */
    @PrePersist
    protected void assignId() {
        // 아직 PK가 없는 새 Entity에만 식별자를 부여한다.
        if (id == null) {
            id = IdGenerator.next();
        }
    }
}
