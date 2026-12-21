package com.hr.core.data.repository.processor;

import com.hr.core.data.model.entity.agent.AgentSessionType;
import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

/**
 * 문의의 작업 차수와 최신 분석 대상을 조회한다.
 */
public interface InquiryProcessorRepository extends JpaRepository<InquiryProcessor, Long> {
    List<InquiryProcessor> findByInquiry_IdOrderByWorkNoDesc(Long inquiryId);
    Optional<InquiryProcessor> findFirstByInquiry_IdOrderByWorkNoDesc(Long inquiryId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<InquiryProcessor> findFirstLockedByInquiry_IdOrderByWorkNoDesc(Long inquiryId);
    @EntityGraph(attributePaths = "agentSession")
    Optional<InquiryProcessor> findFirstByInquiry_IdAndAgentSession_SessionTypeAndAgentSession_UseYnTrueOrderByWorkNoDesc(
            Long inquiryId, AgentSessionType sessionType);
    @EntityGraph(attributePaths = {"agentSession", "user", "inquiry.project"})
    Optional<InquiryProcessor> findReanalysisById(Long id);
    @Query("select processor.inquiry.id from InquiryProcessor processor where processor.id = :id")
    Optional<Long> findInquiryIdById(Long id);
    boolean existsByInquiry_Id(Long inquiryId);
}
