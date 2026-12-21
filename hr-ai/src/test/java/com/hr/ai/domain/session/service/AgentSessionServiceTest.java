package com.hr.ai.domain.session.service;

import com.hr.ai.domain.session.dto.request.AgentReanalysisRequest;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AgentSessionServiceTest {

    private final InquiryRepository inquiryRepository = mock(InquiryRepository.class);
    private final InquiryProcessorRepository processors = mock(InquiryProcessorRepository.class);
    private final AgentSessionMessageRepository messages = mock(AgentSessionMessageRepository.class);
    private final AgentSessionMessageFileRepository files = mock(AgentSessionMessageFileRepository.class);
    private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
    private final ActorDirectory actors = mock(ActorDirectory.class);
    private final Inquiry inquiry = mock(Inquiry.class);
    private final User user = mock(User.class);
    private final InquiryProcessor previous = mock(InquiryProcessor.class);
    private final AgentSession session = mock(AgentSession.class);
    private final AgentSessionService service = new AgentSessionService(inquiryRepository, processors,
            mock(AgentSessionRepository.class), messages, files, mock(AgentExecutionRepository.class),
            mock(AgentAccountRepository.class), mock(UserSettingRepository.class), actors,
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
    void reanalysisWithoutAQuestionCreatesNextWorkInSameSession() {
        when(processors.findInquiryIdById(20L)).thenReturn(Optional.of(1003L));
        when(previous.getId()).thenReturn(20L);
        when(previous.getWorkNo()).thenReturn(2);
        when(previous.getStatus()).thenReturn(ProcessorStatus.COMPLETED);
        when(inquiryRepository.findLockedById(1003L)).thenReturn(Optional.of(inquiry));
        when(processors.findFirstLockedByInquiry_IdOrderByWorkNoDesc(1003L)).thenReturn(Optional.of(previous));
        when(processors.save(any(InquiryProcessor.class))).thenAnswer(invocation -> {
            InquiryProcessor next = invocation.getArgument(0);
            assertThat(next.getAgentSession()).isSameAs(session);
            ReflectionTestUtils.setField(next, "id", 21L);
            return next;
        });
        AgentReanalysisRequest request = new AgentReanalysisRequest();
        ReflectionTestUtils.setField(request, "processorId", 20L);

        assertThat(service.reanalyze(request, "manager").getWorkNo()).isEqualTo(3);
        verify(events).publishEvent(new InquiryReanalysisRequestedEvent(1003L, 21L, null, "manager"));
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

    private AgentSessionMessage message(Long id) {
        return AgentSessionMessage.builder().id(id).agentSession(session).content("테스트")
                .createdAt(LocalDateTime.of(2026, 12, 18, 10, 0)).build();
    }
}
