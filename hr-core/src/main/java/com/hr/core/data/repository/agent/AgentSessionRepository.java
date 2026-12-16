package com.hr.core.data.repository.agent;

import com.hr.core.data.model.entity.agent.AgentSession;
import com.hr.core.data.model.entity.agent.AgentSessionType;
import com.hr.core.data.model.entity.agent.AgentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 프로젝트 또는 문의에 연결된 활성 Agent 세션을 조회한다.
 */
public interface AgentSessionRepository extends JpaRepository<AgentSession, Long> {

    Optional<AgentSession> findFirstByProject_IdAndSessionTypeAndAgentTypeAndUseYnTrueOrderByIdDesc(
            Long projectId, AgentSessionType sessionType, AgentType agentType);

    Optional<AgentSession> findFirstByProject_IdAndSessionTypeAndAgentTypeIsNullAndUseYnTrueOrderByIdDesc(
            Long projectId, AgentSessionType sessionType);

    Optional<AgentSession> findFirstByProject_IdAndSessionTypeAndUseYnTrueOrderByIdDesc(
            Long projectId, AgentSessionType sessionType);

    Optional<AgentSession> findFirstByInquiry_IdAndSessionTypeAndAgentTypeAndUseYnTrueOrderByIdDesc(
            Long inquiryId, AgentSessionType sessionType, AgentType agentType);
}
