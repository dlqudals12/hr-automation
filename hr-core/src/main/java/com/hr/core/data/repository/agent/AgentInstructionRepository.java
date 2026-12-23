package com.hr.core.data.repository.agent;

import com.hr.core.data.model.entity.agent.AgentInstruction;
import com.hr.core.data.model.entity.agent.AgentInstructionOwnerType;
import com.hr.core.data.model.entity.agent.AgentInstructionScopeType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 회사 지침과 프로젝트 연결을 조회하고 저장한다.
 */
public interface AgentInstructionRepository extends JpaRepository<AgentInstruction, Long> {

    Optional<AgentInstruction> findByOwnerTypeAndScopeType(AgentInstructionOwnerType ownerType,
                                                            AgentInstructionScopeType scopeType);

    @EntityGraph(attributePaths = {"appliedProjects.project.customer"})
    List<AgentInstruction> findAllByOwnerTypeAndScopeTypeOrderBySortOrderAscIdDesc(
            AgentInstructionOwnerType ownerType, AgentInstructionScopeType scopeType);

    @EntityGraph(attributePaths = {"appliedProjects.project.customer"})
    Optional<AgentInstruction> findByIdAndOwnerTypeAndScopeType(Long id, AgentInstructionOwnerType ownerType,
                                                                 AgentInstructionScopeType scopeType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AgentInstruction> findLockedByIdAndOwnerTypeAndScopeType(Long id, AgentInstructionOwnerType ownerType,
                                                                       AgentInstructionScopeType scopeType);

    /**
     * 문의 분석용 활성 회사 지침 조회
     */
    @Query("""
            select instruction
            from AgentInstruction instruction
            where instruction.ownerType = :ownerType and instruction.useYn = true
              and (instruction.scopeType = :globalScope
                   or (instruction.scopeType = :projectScope and exists (
                       select link.id from AgentInstructionProject link
                       where link.agentInstruction = instruction and link.project.id = :projectId
                   )))
            order by case when instruction.scopeType = :globalScope then 0 else 1 end,
                     instruction.sortOrder, instruction.id
            """)
    List<AgentInstruction> findAnalysisInstructions(AgentInstructionOwnerType ownerType,
                                                    AgentInstructionScopeType globalScope,
                                                    AgentInstructionScopeType projectScope, Long projectId);

    /**
     * 회사 공통 단일 지침 저장
     */
    @Modifying
    @Query(value = """
            INSERT INTO AGENT_INSTRUCTION (OWNER_TYPE, SCOPE_TYPE, TITLE, CONTENT, CREATED_BY, CREATED_AT, UPDATED_BY, UPDATED_AT)
            VALUES ('COMPANY', 'GLOBAL', '공통 지침', :content, :loginId, CURRENT_TIMESTAMP(6), :loginId, CURRENT_TIMESTAMP(6))
            ON DUPLICATE KEY UPDATE CONTENT = VALUES(CONTENT), UPDATED_BY = VALUES(CREATED_BY),
                UPDATED_AT = CURRENT_TIMESTAMP(6)
            """, nativeQuery = true)
    void writeCompanyGlobal(String content, String loginId);
}
