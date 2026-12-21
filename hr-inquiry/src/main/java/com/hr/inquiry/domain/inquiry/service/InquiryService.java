package com.hr.inquiry.domain.inquiry.service;

import com.hr.core.data.dto.InquirySearchCondition;
import com.hr.core.data.dto.response.InquiryListResponse;
import com.hr.core.data.model.entity.customer.CustomerManager;
import com.hr.core.data.model.entity.file.StoredFile;
import com.hr.core.data.model.entity.inquiry.*;
import com.hr.core.data.model.entity.project.Project;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.TeamGroup;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.repository.history.InquiryHistoryRepository;
import com.hr.core.data.repository.inquiry.InquiryAttachmentRepository;
import com.hr.core.data.repository.inquiry.InquiryCategoryRepository;
import com.hr.core.data.repository.inquiry.InquiryRepository;
import com.hr.core.data.repository.processor.InquiryProcessorRepository;
import com.hr.core.data.repository.project.ProjectRepository;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.core.global.contract.FileStorage;
import com.hr.core.global.contract.ProjectAssignmentAccess;
import com.hr.core.global.exception.BadRequestException;
import com.hr.core.global.exception.ConflictException;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.exception.ForbiddenException;
import com.hr.core.global.util.AuthUtil;
import com.hr.customer.domain.manager.service.CustomerManagerService;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryReplyRequest;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryRequest;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryStatusRequest;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryUpdateRequest;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryDashboardResponse;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryAttachmentResponse;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryHistoryResponse;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryRegisterResponse;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryResponse;
import com.hr.inquiry.domain.inquiry.mapper.InquiryHistoryMapper;
import com.hr.inquiry.event.dto.InquiryRegisteredEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 문의 원문과 상태를 관리하고 접근 범위와 이력 기록을 보장한다.
 */
@Service
@RequiredArgsConstructor
public class InquiryService {
    private final InquiryRepository inquiryRepository;
    private final InquiryAttachmentRepository inquiryAttachmentRepository;
    private final InquiryHistoryRepository inquiryHistoryRepository;
    private final InquiryHistoryMapper inquiryHistoryMapper;
    private final InquiryCategoryRepository inquiryCategoryRepository;
    private final InquiryProcessorRepository inquiryProcessorRepository;
    private final ProjectRepository projectRepository;
    private final CustomerManagerService customerManagerService;
    private final ActorDirectory actorDirectory;
    private final ProjectAssignmentAccess projectAssignmentAccess;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final FileStorage fileStorage;

    /**
     * 문의 대시보드 조회
     */
    @Transactional(readOnly = true)
    public InquiryDashboardResponse dashboard() {
        // 현재 로그인 사용자와 담당 그룹으로 미리보기 범위를 결정한다.
        String loginId = AuthUtil.auth().getLoginId();
        User user = actorDirectory.user(loginId);
        Long userId = user.getId();
        TeamGroup group = user.getTeamGroup();
        Long groupId = group == null ? null : group.getId();

        PageRequest preview = PageRequest.of(0, 5);

        // 각 카드의 총 건수와 미리보기는 Repository가 동일한 조회 조건으로 계산한다.
        Page<InquiryListResponse> myPending = inquiryRepository.search(InquirySearchCondition.builder()
                .scope(InquiryScope.MY).userId(userId).groupId(groupId)
                .inquiryStatus(InquiryStatus.IN_PROGRESS).build(), preview);

        Page<InquiryListResponse> groupPending = inquiryRepository.search(InquirySearchCondition.builder()
                .scope(InquiryScope.GROUP).userId(userId).groupId(groupId)
                .inquiryStatus(InquiryStatus.IN_PROGRESS).build(), preview);

        Page<InquiryListResponse> recent = inquiryRepository.search(InquirySearchCondition.builder()
                .scope(InquiryScope.ALL).userId(userId).groupId(groupId).build(), preview);

        // 데이터가 없는 상태도 대시보드에는 0건으로 표시한다.
        Map<InquiryStatus, Long> statusCounts = new EnumMap<>(InquiryStatus.class);

        for (InquiryStatus status : InquiryStatus.values()) {
            statusCounts.put(status, 0L);
        }

        statusCounts.putAll(inquiryRepository.statusCounts());

        // 상태 건수와 세 목록을 하나의 API 응답으로 조립한다.
        return InquiryDashboardResponse.builder()
                .statusCounts(statusCounts)
                .myPendingInquiries(myPending.getContent())
                .groupPendingInquiries(groupPending.getContent())
                .recentInquiries(recent.getContent())
                .build();
    }

    /**
     * 문의 목록 조회
     */
    @Transactional(readOnly = true)
    public Page<InquiryListResponse> inquiries(InquiryScope scope, Long customerId, Long projectId,
                                               Long categoryId, Long assigneeId, InquiryStatus inquiryStatus,
                                               String keyword, LocalDate receivedFrom, LocalDate receivedTo,
                                               Pageable pageable) {
        // 반대 순서의 기간은 검색 오류로 알려준다.
        if (receivedFrom != null && receivedTo != null && receivedFrom.isAfter(receivedTo)) {
            throw new BadRequestException("접수 종료일이 시작일보다 빠름");
        }

        // 조회 범위는 클라이언트 사용자 ID가 아닌 인증 정보로 결정한다.
        String loginId = AuthUtil.auth().getLoginId();
        User user = actorDirectory.user(loginId);
        Long userId = user.getId();
        TeamGroup group = user.getTeamGroup();
        Long groupId = group == null ? null : group.getId();

        // 목록과 전체 건수는 같은 조건으로 조회한다.
        return inquiryRepository.search(InquirySearchCondition.builder()
                .scope(scope).userId(userId).groupId(groupId)
                .customerId(customerId).projectId(projectId).categoryId(categoryId).assigneeId(assigneeId)
                .inquiryStatus(inquiryStatus).keyword(keyword)
                .receivedFrom(receivedFrom).receivedTo(receivedTo).build(), pageable);
    }

    /**
     * 문의 조회
     */
    @Transactional(readOnly = true)
    public InquiryResponse inquiry(Long inquiryId) {
        // 전체 목록과 같은 범위에서 상세도 조회한다.
        Inquiry inquiry = inquiryRepository.findById(inquiryId).filter(Inquiry::getUseYn)
                .orElseThrow(DataNotFoundException::new);

        // Entity를 외부로 직접 반환하지 않는다.
        return InquiryResponse.from(inquiry);
    }

    /**
     * 문의 등록
     */
    @Transactional(rollbackFor = IOException.class)
    public InquiryRegisterResponse register(InquiryRequest request, List<MultipartFile> files) throws IOException {
        // 사용할 수 있는 프로젝트인지 먼저 확인한다.
        Project project = projectRepository.findById(request.getProjectId())
                .filter(Project::getUseYn)
                .orElseThrow(() -> new BadRequestException("사용 가능한 프로젝트 없음"));

        // 프로젝트 접근 권한을 확인한 등록자를 문의 담당자로 지정한다.
        User assignee = validateProjectAccess(project);

        // 고객사 담당자는 문의 프로젝트의 고객사에 속해야 한다.
        CustomerManager manager = manager(request.getCustomerManagerId(), project.getCustomer().getId());

        // 문의 원문을 RECEIVED 상태로 저장하고 카테고리는 최초 분석에서 분류한다.
        Inquiry inquiry = inquiryRepository.save(Inquiry.builder()

                .project(project)
                .customerManager(manager)
                .user(assignee)
                .externalCommunityId(request.getExternalCommunityId())
                .title(request.getTitle())
                .content(request.getContent())
                .build());

        // 최초 접수 사건은 문의와 같은 트랜잭션에 남긴다.
        inquiryHistoryRepository.save(inquiryHistoryMapper.toHistory(inquiry, null, "REGISTERED", "문의 등록"));

        // 업로드 순서대로 원본을 저장하고 공통 파일 ID를 문의에 연결한다.
        for (int index = 0; index < files.size(); index++) {
            MultipartFile attachment = files.get(index);
            StoredFile file = fileStorage.store(attachment.getOriginalFilename(), attachment.getContentType(),
                    attachment.getInputStream(), assignee.getLoginId());
            inquiryAttachmentRepository.save(InquiryAttachment.builder()
                    .inquiry(inquiry)
                    .file(file)
                    .sortOrder(index)
                    .build());
        }

        // 등록 커밋 뒤 AI 모듈이 최초 분석을 접수할 수 있도록 알린다.
        applicationEventPublisher.publishEvent(new InquiryRegisteredEvent(inquiry.getId()));

        // 상세 이동에 필요한 ID만 반환한다.
        return new InquiryRegisterResponse(inquiry.getId());
    }

    /**
     * 문의 첨부 목록 조회
     */
    @Transactional(readOnly = true)
    public List<InquiryAttachmentResponse> attachments(Long inquiryId) {
        // 문의의 프로젝트에 접근할 수 있는 사용자에게만 첨부 정보를 제공한다.
        Inquiry inquiry = accessible(inquiryId);
        return inquiryAttachmentRepository.findAllByInquiry_IdAndUseYnTrueOrderBySortOrderAscIdAsc(inquiry.getId())
                .stream()
                .map(InquiryAttachmentResponse::from)
                .toList();
    }

    /**
     * 문의 수정
     */
    @Transactional
    public void update(InquiryUpdateRequest request) {
        // 조회 권한과 문의 존재를 확인한다.
        Inquiry inquiry = accessible(request.getInquiryId());

        // 작업 차수가 생겼으면 원문을 고칠 수 없다.
        if (inquiryProcessorRepository.existsByInquiry_Id(inquiry.getId())) {
            throw new ConflictException("AI 분석 시작 후에는 문의를 수정할 수 없음");
        }

        // 답변 완료된 문의를 수정하지 않는다.
        if (inquiry.getInquiryStatus() == InquiryStatus.COMPLETED) {
            throw new ConflictException("답변 완료 문의는 수정할 수 없음");
        }

        // 수정된 카테고리도 사용 가능해야 한다.
        InquiryCategory category = category(request.getCategoryId());

        // 바뀐 내부 담당자도 프로젝트 담당 그룹에 속해야 한다.
        Project project = inquiry.getProject();
        User assignee = assignee(request.getUserId(), project.getTeamGroup().getId());

        // 검증한 원문만 Entity 메서드로 변경한다.
        inquiry.update(category, assignee, request.getTitle(), request.getContent());

        // 수정 사건을 동일 트랜잭션의 이력에 남긴다.
        inquiryHistoryRepository.save(inquiryHistoryMapper.toHistory(inquiry, null, "UPDATED", "문의 정보 수정"));
    }

    /**
     * 문의 상태 변경
     */
    @Transactional
    public void status(InquiryStatusRequest request) {
        // 조회 권한과 문의 존재를 확인한다.
        Inquiry inquiry = accessible(request.getInquiryId());

        // 접수 대기에서만 명시적 접수·반려를 허용한다.
        if (inquiry.getInquiryStatus() != InquiryStatus.RECEIVED) {
            throw new ConflictException("접수 대기 문의만 상태를 변경할 수 있음");
        }

        // 처리 중과 반려만 이 API로 변경한다.
        if (request.getInquiryStatus() != InquiryStatus.IN_PROGRESS
                && request.getInquiryStatus() != InquiryStatus.REJECTED) {
            throw new BadRequestException("허용되지 않은 문의 상태");
        }

        // 반려 사유는 이력에서 확인할 수 있어야 한다.
        if (request.getInquiryStatus() == InquiryStatus.REJECTED
                && (request.getReason() == null || request.getReason().isBlank())) {
            throw new BadRequestException("반려 사유 필요");
        }

        // Entity의 상태 변경과 이력 저장을 함께 처리한다.
        inquiry.changeStatus(request.getInquiryStatus());

        inquiryHistoryRepository.save(inquiryHistoryMapper.toHistory(inquiry, null, "STATUS_CHANGED",
                request.getReason() == null ? request.getInquiryStatus().name() : request.getReason()));
    }

    /**
     * 답변 완료
     */
    @Transactional
    public void reply(InquiryReplyRequest request) {
        // 답변 대상 문의에 대한 접근을 확인한다.
        Inquiry inquiry = accessible(request.getInquiryId());

        // 중복 답변은 상태 변경 없이 거절한다.
        if (inquiry.getInquiryStatus() != InquiryStatus.IN_PROGRESS) {
            throw new ConflictException("답변할 수 없는 문의 상태");
        }

        // 최신 작업 차수가 완료된 경우에만 최종 답변을 확정한다.
        boolean workCompleted = inquiryProcessorRepository.findFirstByInquiry_IdOrderByWorkNoDesc(inquiry.getId())
                .map(processor -> processor.getStatus() == ProcessorStatus.COMPLETED)
                .orElse(false);

        if (!workCompleted) {
            throw new ConflictException("완료된 작업 차수가 필요함");
        }

        // 최종 답변 작성자를 로그인 사용자로 기록한다.
        User replyUser = actorDirectory.user(AuthUtil.auth().getLoginId());

        // 답변과 문의 완료 상태를 함께 갱신한다.
        inquiry.complete(request.getReplyContent(), replyUser, LocalDateTime.now());

        // 답변 완료 사건을 동일 트랜잭션에 남긴다.
        inquiryHistoryRepository.save(inquiryHistoryMapper.toHistory(inquiry, null, "REPLIED", "답변 완료"));
    }

    /**
     * 문의 이력 조회
     */
    @Transactional(readOnly = true)
    public Page<InquiryHistoryResponse> histories(Long inquiryId, Pageable pageable) {
        // 존재하는 문의의 이력만 조회한다.
        inquiryRepository.findById(inquiryId).filter(Inquiry::getUseYn)
                .orElseThrow(DataNotFoundException::new);

        // 저장 Entity 대신 화면 DTO로 변환한다.
        return inquiryHistoryRepository.findByInquiryIdOrderByCreatedAtDescIdDesc(inquiryId, pageable)
                .map(InquiryHistoryResponse::from);
    }

    /**
     * 접근 가능한 문의 조회
     */
    private Inquiry accessible(Long inquiryId) {
        // 존재하지 않는 문의는 상세 정보가 유출되지 않도록 404로 응답한다.
        Inquiry inquiry = inquiryRepository.findById(inquiryId).filter(Inquiry::getUseYn)
                .orElseThrow(DataNotFoundException::new);

        // 프로젝트 담당 그룹을 기준으로 상세 접근을 검사한다.
        Project project = inquiry.getProject();

        validateProjectAccess(project);

        return inquiry;
    }

    /**
     * 작업 차수 변경 권한 검증
     */
    @Transactional(readOnly = true)
    public void validateProcessorChange(Long inquiryId) {
        // 기존 문의와 담당 그룹 접근을 함께 검증한다.
        Inquiry inquiry = accessible(inquiryId);

        // 답변 완료 또는 반려된 문의의 작업 조건을 변경하지 않는다.
        if (inquiry.getInquiryStatus() == InquiryStatus.COMPLETED
                || inquiry.getInquiryStatus() == InquiryStatus.REJECTED) {
            throw new ConflictException("작업 조건을 변경할 수 없는 문의 상태");
        }
    }

    /**
     * 프로젝트 접근 검증
     */
    private User validateProjectAccess(Project project) {
        // 관리자는 담당 그룹 제한 없이 접근한다.
        String loginId = AuthUtil.auth().getLoginId();

        User user = actorDirectory.user(loginId);

        if (user.getRoleType() == Role.ADMIN) {
            return user;
        }

        // 일반 사용자는 현재 담당 그룹의 프로젝트만 다룬다.
        if (user.getTeamGroup() == null
                || !project.getTeamGroup().getId().equals(user.getTeamGroup().getId())) {
            throw new ForbiddenException();
        }

        // 접근 권한을 확인한 사용자를 등록 시 담당자로 재사용한다.
        return user;
    }

    /**
     * 문의 카테고리 검증
     */
    private InquiryCategory category(Long categoryId) {
        // 분류를 지정하지 않은 문의도 등록할 수 있다.
        if (categoryId == null) {
            return null;
        }

        // 비활성 또는 존재하지 않는 분류는 연결하지 않는다.
        return inquiryCategoryRepository.findById(categoryId).filter(InquiryCategory::getUseYn)
                .orElseThrow(() -> new BadRequestException("사용 가능한 카테고리 없음"));
    }

    /**
     * 고객사 담당자 검증
     */
    private CustomerManager manager(Long managerId, Long customerId) {
        // 고객사 담당자가 지정되지 않으면 소속을 확인할 필요가 없다.
        if (managerId == null) {
            return null;
        }

        // 사용 중이며 프로젝트 고객사에 속한 담당자만 연결한다.
        return customerManagerService.validateForCustomer(managerId, customerId);
    }

    /**
     * 문의 담당자 검증
     */
    private User assignee(Long userId, Long groupId) {
        // 담당자가 지정되지 않으면 그룹 소속 검사를 생략한다.
        if (userId == null) {
            return null;
        }

        // 활성 사용자와 담당 그룹 소속을 공통 계약으로 확인한다.
        return projectAssignmentAccess.validateProjectAssignee(groupId, userId);
    }
}
