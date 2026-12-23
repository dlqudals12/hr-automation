package com.hr.ai.domain.session.service;

import com.hr.ai.domain.session.dto.request.AgentReanalysisRequest;
import com.hr.ai.domain.session.dto.request.AgentMessageRequest;
import com.hr.ai.event.InquiryReanalysisRequestedEvent;
import com.hr.core.data.model.entity.agent.*;
import com.hr.core.data.model.entity.inquiry.*;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.repository.agent.*;
import com.hr.core.data.repository.agentaccount.AgentAccountRepository;
import com.hr.core.data.repository.inquiry.InquiryRepository;
import com.hr.core.data.repository.processor.InquiryProcessorRepository;
import com.hr.core.data.repository.user.UserSettingRepository;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.core.global.contract.FileStorage;
import com.hr.core.global.exception.ConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AgentSessionServiceTest {

    private final InquiryRepository inquiryRepository = mock(InquiryRepository.class);
    private final InquiryProcessorRepository processors = mock(InquiryProcessorRepository.class);
    private final AgentSessionMessageRepository messages = mock(AgentSessionMessageRepository.class);
    private final AgentSessionMessageFileRepository files = mock(AgentSessionMessageFileRepository.class);
    private final AgentExecutionRepository executions = mock(AgentExecutionRepository.class);
    private final AgentAccountRepository accounts = mock(AgentAccountRepository.class);
    private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
    private final ActorDirectory actors = mock(ActorDirectory.class);
    private final Inquiry inquiry = mock(Inquiry.class);
    private final User user = mock(User.class);
    private final InquiryProcessor previous = mock(InquiryProcessor.class);
    private final AgentSession session = mock(AgentSession.class);
    private final AgentSessionService service = new AgentSessionService(inquiryRepository, processors,
            mock(AgentSessionRepository.class), messages, files, executions,
            accounts, mock(UserSettingRepository.class), actors,
            mock(FileStorage.class), events);

    @BeforeEach
    void prepareInquiry() {
        when(actors.user("manager")).thenReturn(user);
        when(user.getRoleType()).thenReturn(Role.ADMIN);
        when(inquiry.getId()).thenReturn(1003L);
        when(inquiry.getUseYn()).thenReturn(true);
        when(inquiry.getInquiryStatus()).thenReturn(InquiryStatus.IN_PROGRESS);
        when(session.getId()).thenReturn(12L);
        when(previous.getAgentSession()).thenReturn(session);
        when(processors.findFirstByInquiry_IdAndAgentSession_SessionTypeAndAgentSession_UseYnTrueOrderByWorkNoDesc(
                1003L, AgentSessionType.INQUIRY_WORK)).thenReturn(Optional.of(previous));
    }

    @Test
    void reanalysisWithoutInstructionsKeepsTheSelectedWorkAndSession() {
        when(processors.findInquiryIdById(20L)).thenReturn(Optional.of(1003L));
        when(previous.getId()).thenReturn(20L);
        when(previous.getWorkNo()).thenReturn(2);
        when(previous.getStatus()).thenReturn(ProcessorStatus.READY);
        when(session.getUseYn()).thenReturn(true);
        when(session.getAgentType()).thenReturn(AgentType.CODEX);
        when(user.getId()).thenReturn(7L);
        when(inquiryRepository.findLockedById(1003L)).thenReturn(Optional.of(inquiry));
        when(processors.findLockedById(20L)).thenReturn(Optional.of(previous));
        when(accounts.findAvailableAccount(AgentType.CODEX, 7L)).thenReturn(Optional.of(mock(AgentAccount.class)));
        when(executions.save(any(AgentExecution.class))).thenAnswer(invocation -> {
            AgentExecution execution = invocation.getArgument(0);
            assertThat(execution.getAgentSession()).isSameAs(session);
            assertThat(execution.getInquiryProcessor()).isSameAs(previous);
            ReflectionTestUtils.setField(execution, "id", 30L);
            return execution;
        });
        AgentReanalysisRequest request = new AgentReanalysisRequest();
        ReflectionTestUtils.setField(request, "processorId", 20L);

        var response = service.reanalyze(request, "manager");

        assertThat(response.getWorkNo()).isEqualTo(2);
        assertThat(response.getProcessorId()).isEqualTo("20");
        verify(previous).restartAnalysis();
        verify(processors, never()).save(any(InquiryProcessor.class));
        verify(events).publishEvent(new InquiryReanalysisRequestedEvent(1003L, 20L, 30L, null, "manager"));
    }

    @Test
    void reanalysisRejectsAWorkThatIsNotReady() {
        when(processors.findInquiryIdById(20L)).thenReturn(Optional.of(1003L));
        when(inquiryRepository.findLockedById(1003L)).thenReturn(Optional.of(inquiry));
        when(processors.findLockedById(20L)).thenReturn(Optional.of(previous));
        when(previous.getStatus()).thenReturn(ProcessorStatus.COMPLETED);
        AgentReanalysisRequest request = new AgentReanalysisRequest();
        ReflectionTestUtils.setField(request, "processorId", 20L);

        assertThatThrownBy(() -> service.reanalyze(request, "manager")).isInstanceOf(ConflictException.class);
        verifyNoInteractions(executions, events);
    }

    @Test
    void newestPageDiscardsExtraRowBeforeReversing() {
        when(inquiryRepository.findById(1003L)).thenReturn(Optional.of(inquiry));
        when(messages.findByAgentSession_IdOrderByCreatedAtDescIdDesc(12L, PageRequest.of(0, 3)))
                .thenReturn(List.of(message(3L), message(2L), message(1L)));
        when(files.findByAgentSessionMessage_IdInOrderByIdAsc(any())).thenReturn(List.of());

        var result = service.messages(1003L, null, 2, "manager");

        assertThat(result.getMessages()).extracting("messageId").containsExactly("2", "3");
        assertThat(result.getNextBeforeMessageId()).isEqualTo("2");
        assertThat(result.isHasMore()).isTrue();
    }

    @Test
    void questionAuditUsesTheAuthenticatedRequesterWithoutThreadAuthentication() throws Exception {
        SecurityContextHolder.clearContext();
        when(user.getId()).thenReturn(7L);
        when(user.getLoginId()).thenReturn("manager");
        when(session.getAgentType()).thenReturn(AgentType.CODEX);
        when(previous.getStatus()).thenReturn(ProcessorStatus.READY);
        when(inquiryRepository.findLockedById(1003L)).thenReturn(Optional.of(inquiry));
        when(processors.findFirstLockedByInquiry_IdOrderByWorkNoDesc(1003L)).thenReturn(Optional.of(previous));
        when(accounts.findAvailableAccount(AgentType.CODEX, 7L)).thenReturn(Optional.of(mock(AgentAccount.class)));
        when(executions.save(any(AgentExecution.class))).thenAnswer(invocation -> {
            AgentExecution execution = invocation.getArgument(0);
            ReflectionTestUtils.setField(execution, "id", 30L);
            return execution;
        });
        when(messages.save(any(AgentSessionMessage.class))).thenAnswer(invocation -> {
            AgentSessionMessage message = invocation.getArgument(0);
            ReflectionTestUtils.setField(message, "id", 41L);
            ReflectionTestUtils.invokeMethod(message, "prepare");
            assertThat(message.getCreatedBy()).isEqualTo("manager");
            return message;
        });
        AgentMessageRequest request = new AgentMessageRequest();
        ReflectionTestUtils.setField(request, "inquiryId", 1003L);
        ReflectionTestUtils.setField(request, "content", "확인 부탁드립니다.");

        assertThat(service.send(request, List.of(), "manager").getMessageId()).isEqualTo("41");
    }

    private AgentSessionMessage message(Long id) {
        return AgentSessionMessage.builder().id(id).agentSession(session).content("테스트")
                .createdAt(LocalDateTime.of(2026, 12, 18, 10, 0)).build();
    }
}
