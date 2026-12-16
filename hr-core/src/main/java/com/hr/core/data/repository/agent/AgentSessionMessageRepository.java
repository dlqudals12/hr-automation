package com.hr.core.data.repository.agent;

import com.hr.core.data.model.entity.agent.AgentSessionMessage;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Agent 세션의 분석 보고서 메시지를 저장한다.
 */
public interface AgentSessionMessageRepository extends JpaRepository<AgentSessionMessage, Long> {
}
