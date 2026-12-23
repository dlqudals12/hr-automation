package com.hr.ai.domain.session.service;

import com.hr.ai.domain.session.dto.request.AgentMessageRequest;
import com.hr.ai.domain.session.dto.request.AgentReanalysisRequest;
import com.hr.ai.domain.session.dto.response.*;
import com.hr.ai.event.AgentChatRequestedEvent;
import com.hr.ai.event.InquiryReanalysisRequestedEvent;
import com.hr.core.data.model.entity.agent.*;
import com.hr.core.data.model.entity.file.StoredFile;
import com.hr.core.data.model.entity.inquiry.*;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.model.entity.user.UserSetting;
import com.hr.core.data.repository.agent.*;
import com.hr.core.data.repository.agentaccount.AgentAccountRepository;
import com.hr.core.data.repository.inquiry.InquiryRepository;
import com.hr.core.data.repository.processor.InquiryProcessorRepository;
import com.hr.core.data.repository.user.UserSettingRepository;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.core.global.contract.FileStorage;
import com.hr.core.global.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 고정 문의 세션의 조회, 대화 저장과 다음 차수 접수를 담당한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AgentSessionService {

    static final String CHAT = "CHAT";
    static final List<String> ACTIVE = List.of("REQUESTED", "RUNNING");

    private final InquiryRepository inquiryRepository;
    private final InquiryProcessorRepository inquiryProcessorRepository;
    private final AgentSessionRepository agentSessionRepository;
    private final AgentSessionMessageRepository agentSessionMessageRepository;
    private final AgentSessionMessageFileRepository agentSessionMessageFileRepository;
    private final AgentExecutionRepository agentExecutionRepository;
    private final AgentAccountRepository agentAccountRepository;
    private final UserSettingRepository userSettingRepository;
    private final ActorDirectory actorDirectory;
    private final FileStorage fileStorage;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * 문의 작업 세션 조회
     */
    public AgentSessionResponse session(Long inquiryId, String loginId) {
        // 문의와 현재 선택 가능한 실행 계정을 기준으로 화면 정보를 구성한다.
        User user = actorDirectory.user(loginId);
        Inquiry inquiry = inquiryRepository.findById(inquiryId).orElseThrow(DataNotFoundException::new);
        validateAccess(inquiry, user);
        InquiryProcessor latest = inquiryProcessorRepository.findFirstByInquiry_IdOrderByWorkNoDesc(inquiryId).orElse(null);
        AgentSession session = workSession(inquiryId);
        AgentType agentType = agentType(session, user);
        AgentAccount available = agentAccountRepository.findAvailableAccount(agentType, user.getId()).orElse(null);
        AgentAccount account = session == null ? available : agentExecutionRepository
                .findFirstByAgentSession_IdAndUser_IdAndExecutionTypeOrderByIdDesc(session.getId(), user.getId(), CHAT)
                .map(AgentExecution::getAgentAccount).orElse(available);
        boolean busy = session != null && agentExecutionRepository
                .existsByAgentSession_IdAndStatusIn(session.getId(), ACTIVE);

        return AgentSessionResponse.builder()
                .sessionId(session == null ? null : session.getId().toString())
                .agentType(agentType.name())
                .accountName(account == null ? null : account.getAccountName())
                .primaryUsedPercent(account == null ? null : account.getPrimaryUsedPercent())
                .primaryResetAt(account == null ? null : account.getPrimaryResetAt())
                .secondaryUsedPercent(account == null ? null : account.getSecondaryUsedPercent())
                .secondaryResetAt(account == null ? null : account.getSecondaryResetAt())
                .canSend(available != null && latest != null && canStart(inquiry, latest) && !busy)
                .build();
    }

    /**
     * 문의 대화 메시지 목록 조회
     */
    public AgentMessagePageResponse messages(Long inquiryId, Long beforeMessageId, int size, String loginId) {
        // 문의 범위와 조회 구간을 검증한다.
        validateAccess(inquiryRepository.findById(inquiryId).orElseThrow(DataNotFoundException::new),
                actorDirectory.user(loginId));

        if (size < 1 || size > 100) {
            throw new BadRequestException("메시지 조회 건수는 1~100이어야 합니다.");
        }

        AgentSession session = workSession(inquiryId);

        if (session == null) {
            return new AgentMessagePageResponse(List.of(), null, false);
        }

        // 최신순으로 한 건을 더 읽어 이전 메시지 존재 여부를 확인한다.
        PageRequest pageable = PageRequest.of(0, size + 1);
        List<AgentSessionMessage> found;

        if (beforeMessageId == null) {
            found = agentSessionMessageRepository.findByAgentSession_IdOrderByCreatedAtDescIdDesc(session.getId(), pageable);
        } else {
            AgentSessionMessage cursor = agentSessionMessageRepository.findByIdAndAgentSession_Id(beforeMessageId, session.getId())
                    .orElseThrow(DataNotFoundException::new);
            found = agentSessionMessageRepository.findBefore(session.getId(), cursor.getCreatedAt(), cursor.getId(), pageable);
        }

        // 응답은 화면에서 표시할 시간순으로 뒤집는다.
        boolean hasMore = found.size() > size;
        List<AgentSessionMessage> page = found.subList(0, Math.min(size, found.size()));
        List<AgentMessageResponse> messages = responses(page.reversed());
        String next = hasMore ? page.getLast().getId().toString() : null;
        return new AgentMessagePageResponse(messages, next, hasMore);
    }

    /**
     * 문의 대화 메시지 단건 조회
     */
    public AgentMessageResponse message(Long id, String loginId) {
        // 메시지가 속한 문의의 접근 권한을 다시 확인한다.
        AgentSessionMessage message = agentSessionMessageRepository.findById(id).orElseThrow(DataNotFoundException::new);
        AgentExecution execution = message.getAgentExecution();

        if (execution == null || execution.getInquiryProcessor() == null
                || message.getAgentSession().getSessionType() != AgentSessionType.INQUIRY_WORK) {
            throw new DataNotFoundException();
        }

        validateAccess(execution.getInquiryProcessor().getInquiry(), actorDirectory.user(loginId));
        return responses(List.of(message)).getFirst();
    }

    /**
     * 문의 대화 전송
     */
    @Transactional(rollbackFor = IOException.class)
    public AgentMessageResponse send(AgentMessageRequest request, List<MultipartFile> files, String loginId) throws IOException {
        // 문의 행을 잠가 차수 생성과 같은 세션의 질문 전송을 직렬화한다.
        Inquiry inquiry = inquiryRepository.findLockedById(request.getInquiryId()).orElseThrow(DataNotFoundException::new);
        User user = actorDirectory.user(loginId);
        validateAccess(inquiry, user);
        InquiryProcessor latest = inquiryProcessorRepository.findFirstLockedByInquiry_IdOrderByWorkNoDesc(inquiry.getId())
                .orElseThrow(() -> new ConflictException("최초 분석이 접수된 뒤 대화를 시작할 수 있습니다."));

        if (!canStart(inquiry, latest)) {
            throw new ConflictException("현재 문의에서 대화를 시작할 수 없습니다.");
        }

        // 파일만 올리는 메시지도 허용한다.
        String text = request.getContent() == null ? "" : request.getContent().strip();

        if (text.isEmpty() && files.isEmpty()) {
            throw new BadRequestException("메시지 또는 첨부파일을 입력해 주세요.");
        }

        AgentSession session = workSession(inquiry.getId());

        if (session != null) {
            validateIdle(session);
        }

        AgentType agentType = agentType(session, user);
        AgentAccount account = agentAccountRepository.findAvailableAccount(agentType, user.getId())
                .orElseThrow(() -> new ConflictException("사용 가능한 AI 계정이 없습니다."));

        // 기존 세션이 없을 때만 최초 문의 세션을 연결한다.
        if (session == null) {
            session = agentSessionRepository.save(AgentSession.builder()
                    .project(inquiry.getProject()).agentType(agentType).title(inquiry.getTitle())
                    .sessionType(AgentSessionType.INQUIRY_WORK).build());
            session.classify(inquiry.getInquiryCategory());
            latest.connectAgentSession(session);
        }

        // 사용자와 실제 실행 계정을 실행 단위로 고정한다.
        AgentExecution execution = agentExecutionRepository.save(AgentExecution.builder()
                .user(user).agentAccount(account).agentSession(session).inquiryProcessor(latest)
                .executionType(CHAT).build());
        AgentSessionMessage message = agentSessionMessageRepository.save(AgentSessionMessage.builder()
                .agentSession(session).agentExecution(execution).role("USER").messageType(CHAT).content(text)
                .createdBy(user.getLoginId()).build());

        // 원본과 메타데이터를 질문에 연결한 뒤에만 비동기 실행을 접수한다.
        for (MultipartFile attachment : files) {
            StoredFile file = fileStorage.store(attachment.getOriginalFilename(), attachment.getContentType(),
                    attachment.getInputStream(), loginId);
            agentSessionMessageFileRepository.save(AgentSessionMessageFile.builder()
                    .agentSessionMessage(message).file(file).build());
        }

        applicationEventPublisher.publishEvent(new AgentChatRequestedEvent(message.getId()));
        return responses(List.of(message)).getFirst();
    }

    /**
     * 현재 차수 재분석 접수
     */
    @Transactional
    public AgentReanalysisResponse reanalyze(AgentReanalysisRequest request, String loginId) {
        // 문의와 선택한 차수를 잠가 대화와 재분석이 겹치지 않도록 한다.
        Long inquiryId = inquiryProcessorRepository.findInquiryIdById(request.getProcessorId())
                .orElseThrow(DataNotFoundException::new);
        Inquiry inquiry = inquiryRepository.findLockedById(inquiryId)
                .orElseThrow(DataNotFoundException::new);
        User user = actorDirectory.user(loginId);
        validateAccess(inquiry, user);
        InquiryProcessor processor = inquiryProcessorRepository.findLockedById(request.getProcessorId())
                .orElseThrow(DataNotFoundException::new);

        if (processor.getStatus() != ProcessorStatus.READY
                || List.of(InquiryStatus.COMPLETED, InquiryStatus.REJECTED).contains(inquiry.getInquiryStatus())) {
            throw new ConflictException("실행 준비 상태의 작업 차수에서만 재분석할 수 있습니다.");
        }

        // 대화가 진행 중이면 분석과 같은 세션에서 겹치지 않도록 거부한다.
        AgentSession session = processor.getAgentSession() == null ? workSession(inquiry.getId()) : processor.getAgentSession();

        if (session == null || !Boolean.TRUE.equals(session.getUseYn())) {
            throw new ConflictException("재분석할 문의 작업 세션이 없습니다.");
        }

        validateIdle(session);
        AgentAccount account = agentAccountRepository.findAvailableAccount(session.getAgentType(), user.getId())
                .orElseThrow(() -> new ConflictException("사용 가능한 AI 계정이 없습니다."));
        UserSetting setting = userSettingRepository.findByUser_Id(user.getId()).orElse(null);

        // 기존 차수에서 요청자와 실행 계정을 새 분석 실행 이력으로 기록한다.
        processor.connectAgentSession(session);
        processor.restartAnalysis();
        AgentExecution execution = agentExecutionRepository.save(AgentExecution.builder()
                .agentSession(session).agentAccount(account).inquiryProcessor(processor).user(user)
                .executionType("ANALYSIS")
                .model(setting == null ? null : setting.getModel())
                .reasoningEffort(setting == null ? null : setting.getReasoningEffort())
                .build());
        applicationEventPublisher.publishEvent(new InquiryReanalysisRequestedEvent(
                inquiry.getId(), processor.getId(), execution.getId(), request.getAdditionalInstructions(), loginId));
        return new AgentReanalysisResponse(processor.getId().toString(), processor.getWorkNo());
    }

    /**
     * 활성 문의 작업 세션 조회
     */
    private AgentSession workSession(Long inquiryId) {
        return inquiryProcessorRepository
                .findFirstByInquiry_IdAndAgentSession_SessionTypeAndAgentSession_UseYnTrueOrderByWorkNoDesc(
                        inquiryId, AgentSessionType.INQUIRY_WORK)
                .map(InquiryProcessor::getAgentSession).orElse(null);
    }

    /**
     * 고정 Agent 유형 결정
     */
    private AgentType agentType(AgentSession session, User user) {

        if (session != null) {
            return session.getAgentType();
        }

        return userSettingRepository.findByUser_Id(user.getId()).map(UserSetting::getAgentType)
                .orElse(AgentType.CODEX);
    }

    /**
     * 문의 접근 여부 검증
     */
    private void validateAccess(Inquiry inquiry, User user) {

        if (!Boolean.TRUE.equals(inquiry.getUseYn())) {
            throw new DataNotFoundException();
        }

        if (user.getRoleType() != Role.ADMIN && (user.getTeamGroup() == null
                || !inquiry.getProject().getTeamGroup().getId().equals(user.getTeamGroup().getId()))) {
            throw new ForbiddenException();
        }
    }

    /**
     * 현재 차수에서 대화 가능 여부 확인
     */
    private boolean canStart(Inquiry inquiry, InquiryProcessor processor) {
        return !List.of(InquiryStatus.COMPLETED, InquiryStatus.REJECTED).contains(inquiry.getInquiryStatus())
                && !List.of(ProcessorStatus.ANALYZING, ProcessorStatus.RUNNING).contains(processor.getStatus());
    }

    /**
     * 세션 중복 실행 검증
     */
    private void validateIdle(AgentSession session) {

        if (agentExecutionRepository.findFirstLockedByAgentSession_IdAndStatusInOrderByIdDesc(session.getId(), ACTIVE)
                .isPresent()) {
            throw new ConflictException("이 작업 세션에서 AI 요청이 진행 중입니다.");
        }
    }

    /**
     * 대화 목록과 첨부 응답 변환
     */
    private List<AgentMessageResponse> responses(List<AgentSessionMessage> messages) {

        if (messages.isEmpty()) {
            return List.of();
        }

        // 조회 구간에 속하는 첨부만 한 번에 조회한다.
        List<Long> ids = messages.stream().map(AgentSessionMessage::getId).toList();
        Map<Long, List<AgentMessageResponse.AttachmentResponse>> attachments = agentSessionMessageFileRepository
                .findByAgentSessionMessage_IdInOrderByIdAsc(ids).stream()
                .collect(Collectors.groupingBy(link -> link.getAgentSessionMessage().getId(),
                        Collectors.mapping(link -> AgentMessageResponse.AttachmentResponse.builder()
                                .fileId(link.getFile().getId().toString())
                                .name(link.getFile().getOriginalFileName())
                                .build(), Collectors.toList())));
        return messages.stream()
                .map(message -> AgentMessageResponse.from(message, attachments.getOrDefault(message.getId(), List.of())))
                .toList();
    }
}
