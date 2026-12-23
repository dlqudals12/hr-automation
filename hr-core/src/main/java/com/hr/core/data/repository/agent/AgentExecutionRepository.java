package com.hr.core.data.repository.agent;

import com.hr.core.data.model.entity.agent.AgentExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.Collection;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.EntityGraph;

/**
 * Agent 실행 상태와 사용량을 저장한다.
 */
public interface AgentExecutionRepository extends JpaRepository<AgentExecution, Long> {
    Optional<AgentExecution> findFirstByInquiryProcessor_IdAndExecutionTypeOrderByCreatedAtDescIdDesc(Long processorId, String executionType);
    Optional<AgentExecution> findFirstByAgentSession_IdAndUser_IdAndExecutionTypeOrderByIdDesc(Long sessionId, Long userId,
                                                                                              String executionType);
    boolean existsByAgentSession_IdAndStatusIn(Long sessionId, Collection<String> statuses);
    @EntityGraph(attributePaths = {"agentAccount", "agentSession", "user", "inquiryProcessor.inquiry.project"})
    Optional<AgentExecution> findReanalysisById(Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AgentExecution> findFirstLockedByAgentSession_IdAndStatusInOrderByIdDesc(Long sessionId, Collection<String> statuses);
}
