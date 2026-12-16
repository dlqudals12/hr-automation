package com.hr.core.data.repository.agent;

import com.hr.core.data.model.entity.agent.AgentExecution;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Agent 실행 상태와 사용량을 저장한다.
 */
public interface AgentExecutionRepository extends JpaRepository<AgentExecution, Long> {
}
