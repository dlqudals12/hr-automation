package com.hr.core.data.repository.agent;

import com.hr.core.data.model.entity.agent.AgentSessionMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Agent 세션의 분석 보고서 메시지를 저장한다.
 */
public interface AgentSessionMessageRepository extends JpaRepository<AgentSessionMessage, Long> {
    Optional<AgentSessionMessage> findFirstByAgentExecution_InquiryProcessor_IdAndMessageTypeAndRoleOrderByCreatedAtDescIdDesc(
            Long processorId, String messageType, String role);
    @EntityGraph(attributePaths = {"agentExecution.user", "agentExecution.agentAccount"})
    List<AgentSessionMessage> findByAgentSession_IdOrderByCreatedAtDescIdDesc(Long sessionId, Pageable pageable);
    Optional<AgentSessionMessage> findByIdAndAgentSession_Id(Long id, Long sessionId);
    List<AgentSessionMessage> findByAgentSession_IdAndMessageTypeOrderByCreatedAtDescIdDesc(
            Long sessionId, String messageType, Pageable pageable);

    @EntityGraph(attributePaths = {"agentExecution.user", "agentExecution.agentAccount"})
    @Query("""
            select m from AgentSessionMessage m
            where m.agentSession.id = :sessionId
              and (m.createdAt < :createdAt or (m.createdAt = :createdAt and m.id < :id))
            order by m.createdAt desc, m.id desc
            """)
    List<AgentSessionMessage> findBefore(Long sessionId, LocalDateTime createdAt, Long id, Pageable pageable);
}
