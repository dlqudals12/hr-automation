package com.hr.core.data.model.entity.inquiry;

import com.hr.core.data.model.entity.IdGenerator;
import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

/**
 * 문의 분류와 상위 분류 관계를 관리한다.
 */
@Entity
@Table(name = "INQUIRY_CATEGORY")
@Comment("문의 카테고리 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InquiryCategory extends BaseEntity {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("문의 카테고리 ID")
    private Long id;

    @Column(name = "CATEGORY_CODE", nullable = false, length = 100)
    @Comment("카테고리 코드")
    private String categoryCode;

    @Column(name = "CATEGORY_NAME", nullable = false, length = 200)
    @Comment("카테고리명")
    private String categoryName;

    @Column(name = "DESCRIPTION", length = 500)
    @Comment("카테고리 설명")
    private String description;

    @Column(name = "SORT_ORDER", nullable = false)
    @Comment("동일 계층 내 정렬 순서")
    private Integer sortOrder;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn = true;

    @Column(name = "LEVEL", nullable = false)
    @Comment("카테고리 계층 레벨")
    private Integer level;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PARENT_INQUIRY_CATEGORY_ID")
    @Comment("상위 카테고리 ID")
    private InquiryCategory parentInquiryCategory;

    /**
     * 문의 카테고리 생성
     */
    @Builder
    public InquiryCategory(InquiryCategory parentInquiryCategory, Integer level, String categoryCode, String categoryName,
                           String description, Integer sortOrder) {
        this.parentInquiryCategory = parentInquiryCategory;
        this.level = level;
        this.categoryCode = categoryCode;
        this.categoryName = categoryName;
        this.description = description;
        this.sortOrder = sortOrder;
    }

    /**
     * 문의 카테고리 수정
     */
    public void update(InquiryCategory parentInquiryCategory, Integer level, String categoryName, String description, Integer sortOrder) {
        this.parentInquiryCategory = parentInquiryCategory;
        this.level = level;
        this.categoryName = categoryName;
        this.description = description;
        this.sortOrder = sortOrder;
    }

    /**
     * 문의 카테고리 사용 여부 변경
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
