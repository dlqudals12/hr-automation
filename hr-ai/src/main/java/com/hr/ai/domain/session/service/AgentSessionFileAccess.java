package com.hr.ai.domain.session.service;

import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.repository.agent.AgentSessionMessageFileRepository;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.core.global.contract.FileDownloadAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 대화 첨부에 대해 문의 프로젝트의 다운로드 권한을 확인한다.
 */
@Service
@RequiredArgsConstructor
public class AgentSessionFileAccess implements FileDownloadAccess {

    private final AgentSessionMessageFileRepository agentSessionMessageFileRepository;
    private final ActorDirectory actorDirectory;

    /**
     * 대화 첨부 연결 조회
     */
    @Override
    public boolean isAttached(Long fileId) {
        return agentSessionMessageFileRepository.existsByFile_Id(fileId);
    }

    /**
     * 대화 첨부 다운로드 권한 조회
     */
    @Override
    public boolean canDownload(Long fileId, String loginId) {

        if (!isAttached(fileId)) {
            return false;
        }

        // 문의 담당 그룹과 관리자 권한 범위에서만 첨부 원본을 제공한다.
        User user = actorDirectory.user(loginId);

        if (user.getRoleType() == Role.ADMIN) {
            return agentSessionMessageFileRepository
                    .existsByFile_IdAndAgentSessionMessage_AgentExecution_InquiryProcessor_Inquiry_UseYnTrue(fileId);
        }

        return user.getTeamGroup() != null && agentSessionMessageFileRepository
                .existsByFile_IdAndAgentSessionMessage_AgentExecution_InquiryProcessor_Inquiry_UseYnTrueAndAgentSessionMessage_AgentSession_Project_TeamGroup_Id(
                        fileId, user.getTeamGroup().getId());
    }
}
