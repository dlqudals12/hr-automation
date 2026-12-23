package com.hr.core.data.repository.processor;

import com.hr.core.data.model.entity.inquiry.InquiryProcessorTaskHistory;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 문의 개별 작업의 시점별 상태 스냅샷을 저장한다.
 */
public interface InquiryProcessorTaskHistoryRepository extends JpaRepository<InquiryProcessorTaskHistory, Long> {
}
