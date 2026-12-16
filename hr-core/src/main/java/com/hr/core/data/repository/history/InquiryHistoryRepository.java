package com.hr.core.data.repository.history;

import com.hr.core.data.model.entity.inquiry.InquiryHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 문의별 상태 변경 및 처리 사건 이력을 최신순으로 조회한다.
 */
public interface InquiryHistoryRepository extends JpaRepository<InquiryHistory, Long> {
    Page<InquiryHistory> findByInquiryIdOrderByCreatedAtDescIdDesc(Long inquiryId, Pageable pageable);
}
