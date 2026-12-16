package com.hr.core.data.repository.processor;

import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 문의의 작업 차수와 최신 분석 대상을 조회한다.
 */
public interface InquiryProcessorRepository extends JpaRepository<InquiryProcessor, Long> {
    List<InquiryProcessor> findByInquiry_IdOrderByWorkNoDesc(Long inquiryId);
    Optional<InquiryProcessor> findFirstByInquiry_IdOrderByWorkNoDesc(Long inquiryId);
    boolean existsByInquiry_Id(Long inquiryId);
}
