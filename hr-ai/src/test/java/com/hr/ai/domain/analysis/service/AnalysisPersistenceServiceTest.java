package com.hr.ai.domain.analysis.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.ai.domain.analysis.dto.AnalysisRun;
import com.hr.ai.domain.analysis.mapper.InquiryProcessorTaskHistoryMapper;
import com.hr.ai.event.InquiryAnalysisCompletedEvent;
import com.hr.core.data.model.entity.agent.AgentExecution;
import com.hr.core.data.model.entity.agent.AgentSession;
import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import com.hr.core.data.model.entity.inquiry.InquiryProcessorTask;
import com.hr.core.data.model.entity.inquiry.InquiryProcessorTaskHistory;
import com.hr.core.data.model.entity.inquiry.ProcessorTaskStatus;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.repository.agent.AgentExecutionRepository;
import com.hr.core.data.repository.agent.AgentSessionMessageRepository;
import com.hr.core.data.repository.agent.AgentSessionRepository;
import com.hr.core.data.repository.inquiry.InquiryCategoryRepository;
import com.hr.core.data.repository.inquiry.InquiryRepository;
import com.hr.core.data.repository.processor.InquiryProcessorRepository;
import com.hr.core.data.repository.processor.InquiryProcessorTaskHistoryRepository;
import com.hr.core.data.repository.processor.InquiryProcessorTaskRepository;
import com.hr.core.data.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AnalysisPersistenceServiceTest {

    @Test
    void initialAnalysisSavesTheRegisteredTaskHistoryWithTheGeneratedId() {
        AgentSessionRepository sessions = mock(AgentSessionRepository.class);
        AgentExecutionRepository executions = mock(AgentExecutionRepository.class);
        InquiryProcessorTaskRepository tasks = mock(InquiryProcessorTaskRepository.class);
        InquiryProcessorTaskHistoryRepository histories = mock(InquiryProcessorTaskHistoryRepository.class);
        ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
        AnalysisPersistenceService service = new AnalysisPersistenceService(sessions, executions,
                mock(AgentSessionMessageRepository.class), mock(InquiryRepository.class),
                mock(InquiryCategoryRepository.class), mock(InquiryProcessorRepository.class), tasks,
                histories, Mappers.getMapper(InquiryProcessorTaskHistoryMapper.class), mock(UserRepository.class),
                new ObjectMapper(), events);
        InquiryProcessor processor = mock(InquiryProcessor.class);
        AgentExecution execution = mock(AgentExecution.class);
        Inquiry inquiry = mock(Inquiry.class);
        User assignee = mock(User.class);
        when(inquiry.getId()).thenReturn(50L);
        when(inquiry.getTitle()).thenReturn("권한 문의");
        when(inquiry.getUser()).thenReturn(assignee);
        when(assignee.getLoginId()).thenReturn("assignee");
        when(processor.getId()).thenReturn(10L);
        when(processor.getInquiry()).thenReturn(inquiry);
        when(execution.getId()).thenReturn(30L);
        when(execution.getInquiryProcessor()).thenReturn(processor);
        when(sessions.findById(20L)).thenReturn(Optional.of(mock(AgentSession.class)));
        when(executions.findById(30L)).thenReturn(Optional.of(execution));
        when(tasks.save(any(InquiryProcessorTask.class))).thenAnswer(invocation -> {
            InquiryProcessorTask task = invocation.getArgument(0);
            ReflectionTestUtils.setField(task, "id", 40L);
            return task;
        });
        InquiryAnalysisResponse.TaskDto task = new InquiryAnalysisResponse.TaskDto();
        task.setSortOrder(1);
        task.setContent("신청 결과 확인");
        InquiryAnalysisResponse response = new InquiryAnalysisResponse();
        response.setReport("최초 분석 보고서");
        response.setTasks(List.of(task));

        service.completeInquiry(AnalysisRun.builder().sessionId(20L).executionId(30L).build(),
                AgentResponse.<InquiryAnalysisResponse>builder().data(response).build());

        ArgumentCaptor<InquiryProcessorTaskHistory> snapshot = ArgumentCaptor.forClass(InquiryProcessorTaskHistory.class);
        verify(histories).save(snapshot.capture());
        assertThat(snapshot.getValue().getInquiryProcessorTaskId()).isEqualTo(40L);
        assertThat(snapshot.getValue().getInquiryProcessorId()).isEqualTo(10L);
        assertThat(snapshot.getValue().getHistoryType()).isEqualTo("REGISTERED");
        assertThat(snapshot.getValue().getStatus()).isEqualTo(ProcessorTaskStatus.PENDING);
        assertThat(snapshot.getValue().getContent()).isEqualTo("신청 결과 확인");
        verify(events).publishEvent(new InquiryAnalysisCompletedEvent("assignee", 50L, 10L, 30L, "권한 문의"));
    }
}
