package com.hr.core.data.repository.agent;

import com.hr.core.data.model.entity.agent.AgentSessionMessageFile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * 메시지 첨부 연결과 다운로드 접근 범위를 조회한다.
 */
public interface AgentSessionMessageFileRepository extends JpaRepository<AgentSessionMessageFile, Long> {

    @EntityGraph(attributePaths = {"file", "agentSessionMessage"})
    List<AgentSessionMessageFile> findByAgentSessionMessage_IdInOrderByIdAsc(Collection<Long> ids);

    boolean existsByFile_Id(Long fileId);

    boolean existsByFile_IdAndAgentSessionMessage_AgentExecution_InquiryProcessor_Inquiry_UseYnTrue(Long fileId);

    boolean existsByFile_IdAndAgentSessionMessage_AgentExecution_InquiryProcessor_Inquiry_UseYnTrueAndAgentSessionMessage_AgentSession_Project_TeamGroup_Id(
            Long fileId, Long groupId);
}
