package com.hr.core.data.repository.agentaccount;

import com.hr.core.data.model.entity.agent.AgentAccount;
import com.hr.core.data.model.entity.agent.AgentType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 관리용 소유 계정과 실행에 사용할 수 있는 계정을 조회한다.
 */
public interface AgentAccountRepository extends JpaRepository<AgentAccount, Long> {

    String VISIBLE_SCOPE = """
            (a.accountScope = com.hr.core.data.model.entity.agent.AgentAccountScope.COMPANY
                OR (a.accountScope = com.hr.core.data.model.entity.agent.AgentAccountScope.PERSONAL AND a.user.id = :userId))
            """;

    @Query("SELECT a FROM AgentAccount a WHERE " + VISIBLE_SCOPE + " ORDER BY a.id DESC")
    List<AgentAccount> findVisibleAccounts(@Param("userId") Long userId);

    @Query("SELECT a FROM AgentAccount a WHERE a.id = :id AND " + VISIBLE_SCOPE)
    Optional<AgentAccount> findVisibleAccount(@Param("id") Long id, @Param("userId") Long userId);

    Optional<AgentAccount> findByIdAndUser_Id(Long id, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AgentAccount> findLockedById(Long id);

    @Query("""
            SELECT a
            FROM AgentAccount a
            WHERE a.agentType = :agentType
              AND
            """ + VISIBLE_SCOPE + """
              AND a.authStatus = com.hr.core.data.model.entity.agent.AgentAuthStatus.AUTHENTICATED
              AND a.useYn = true
              AND a.accessToken IS NOT NULL
              AND (a.primaryUsedPercent IS NULL OR a.primaryUsedPercent < 100
                   OR a.secondaryUsedPercent IS NULL OR a.secondaryUsedPercent < 100)
            ORDER BY a.primaryUsedPercent ASC
            LIMIT 1
            """)
    Optional<AgentAccount> findAvailableAccount(
            @Param("agentType") AgentType agentType, @Param("userId") Long userId
    );

}
