package com.hr.core.data.model.entity.inquiry;

import com.hr.core.data.model.entity.BaseEntity;
import com.hr.core.data.model.entity.file.StoredFile;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

/**
 * 문의에 첨부한 공통 파일과 표시 순서를 관리한다.
 */
@Getter
@Entity
@Table(name = "INQUIRY_ATTACHMENT")
@Comment("문의 첨부파일 관리")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InquiryAttachment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    @Comment("문의 첨부파일 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "INQUIRY_ID", nullable = false)
    @Comment("문의 ID")
    private Inquiry inquiry;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FILE_ID", nullable = false)
    @Comment("첨부파일 ID")
    private StoredFile file;

    @Column(name = "SORT_ORDER", nullable = false)
    @Comment("첨부파일 정렬 순서")
    private Integer sortOrder;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn = true;

    /**
     * 문의 첨부 연결 생성
     */
    @Builder
    private InquiryAttachment(Inquiry inquiry, StoredFile file, Integer sortOrder) {
        this.inquiry = inquiry;
        this.file = file;
        this.sortOrder = sortOrder;
    }
}
