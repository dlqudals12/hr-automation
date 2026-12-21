package com.hr.core.data.repository.inquiry;

import com.hr.core.data.model.entity.inquiry.InquiryAttachment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 활성 문의 첨부 연결과 접근 범위를 조회하고 연결을 저장한다.
 */
public interface InquiryAttachmentRepository extends JpaRepository<InquiryAttachment, Long> {

    @EntityGraph(attributePaths = "file")
    List<InquiryAttachment> findAllByInquiry_IdAndUseYnTrueOrderBySortOrderAscIdAsc(Long inquiryId);

    boolean existsByFile_Id(Long fileId);

    boolean existsByFile_IdAndUseYnTrueAndInquiry_UseYnTrue(Long fileId);

    boolean existsByFile_IdAndUseYnTrueAndInquiry_UseYnTrueAndInquiry_Project_TeamGroup_Id(Long fileId, Long teamGroupId);
}
