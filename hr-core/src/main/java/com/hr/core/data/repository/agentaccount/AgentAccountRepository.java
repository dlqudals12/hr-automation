package com.hr.core.data.repository.agentaccount;

import com.hr.core.data.model.entity.agent.AgentAccount;
import com.hr.core.data.model.entity.agent.AgentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 사용자 소유 범위로 Agent 계정을 조회한다.
 */
public interface AgentAccountRepository extends JpaRepository<AgentAccount, Long> {

    List<AgentAccount> findByUser_IdOrderByIdDesc(Long userId);

    Optional<AgentAccount> findByIdAndUser_Id(Long id, Long userId);

    @Query("""
            SELECT a
            FROM AgentAccount a
            WHERE a.agentType = :agentType
              AND a.authStatus = com.hr.core.data.model.entity.agent.AgentAuthStatus.AUTHENTICATED
              AND a.useYn = true
              AND a.accessToken IS NOT NULL
              AND (a.primaryUsedPercent IS NULL OR a.primaryUsedPercent < 100
                   OR a.secondaryUsedPercent IS NULL OR a.secondaryUsedPercent < 100)
            ORDER BY a.primaryUsedPercent ASC
            LIMIT 1
            """)
    Optional<AgentAccount> findAvailableAccount(
            @Param("agentType") AgentType agentType
    );

}
