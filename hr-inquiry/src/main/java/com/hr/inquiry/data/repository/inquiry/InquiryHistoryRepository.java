package com.hr.inquiry.data.repository.inquiry;

import com.hr.core.data.model.entity.inquiry.InquiryHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 문의별 상태 변경 이력을 변경 시각 역순으로 조회하고 저장한다.
 */
public interface InquiryHistoryRepository extends JpaRepository<InquiryHistory, Long> {

    List<InquiryHistory> findByInquiryIdOrderByChangedAtDesc(Long inquiryId);
}
