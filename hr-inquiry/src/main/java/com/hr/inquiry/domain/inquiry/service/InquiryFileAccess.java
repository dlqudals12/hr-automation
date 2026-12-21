package com.hr.inquiry.domain.inquiry.service;

import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.TeamGroup;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.repository.inquiry.InquiryAttachmentRepository;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.core.global.contract.FileDownloadAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 공통 다운로드에서 문의 첨부에 대한 프로젝트 접근을 검증한다.
 */
@Service
@RequiredArgsConstructor
public class InquiryFileAccess implements FileDownloadAccess {

    private final InquiryAttachmentRepository inquiryAttachmentRepository;
    private final ActorDirectory actorDirectory;

    /**
     * 문의 첨부 연결 여부 조회
     */
    @Override
    public boolean isAttached(Long fileId) {
        // 비활성 연결도 독립 파일 권한으로 우회하지 못하게 한다.
        return inquiryAttachmentRepository.existsByFile_Id(fileId);
    }

    /**
     * 문의 첨부 다운로드 권한 조회
     */
    @Override
    public boolean canDownload(Long fileId, String loginId) {
        // 로그인 사용자의 현재 역할과 소속을 기준으로 조회한다.
        User user = actorDirectory.user(loginId);

        // 관리자는 사용 중인 문의에 연결된 첨부에 접근할 수 있다.
        if (user.getRoleType() == Role.ADMIN) {
            return inquiryAttachmentRepository.existsByFile_IdAndUseYnTrueAndInquiry_UseYnTrue(fileId);
        }

        // 일반 사용자는 소속 그룹의 활성 문의 첨부에만 접근할 수 있다.
        TeamGroup group = user.getTeamGroup();
        return group != null && inquiryAttachmentRepository
                .existsByFile_IdAndUseYnTrueAndInquiry_UseYnTrueAndInquiry_Project_TeamGroup_Id(fileId, group.getId());
    }
}
