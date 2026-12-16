package com.hr.core.data.repository.processor;

import com.hr.core.data.model.entity.inquiry.InquiryProcessorTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 작업 차수에 포함된 예상 작업과 선택 상태를 순서대로 조회한다.
 */
public interface InquiryProcessorTaskRepository extends JpaRepository<InquiryProcessorTask, Long> {
    List<InquiryProcessorTask> findByInquiryProcessor_IdAndUseYnTrueOrderBySortOrderAscIdAsc(Long processorId);
}
