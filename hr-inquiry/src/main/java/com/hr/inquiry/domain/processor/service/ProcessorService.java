package com.hr.inquiry.domain.processor.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.core.data.model.entity.agent.AgentExecution;
import com.hr.core.data.model.entity.agent.AgentSessionMessage;
import com.hr.core.data.model.entity.inquiry.InquiryProcessorTask;
import com.hr.core.data.repository.agent.AgentExecutionRepository;
import com.hr.core.data.repository.agent.AgentSessionMessageRepository;
import com.hr.core.global.exception.BadRequestException;
import com.hr.core.global.exception.ConflictException;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import com.hr.core.data.model.entity.inquiry.ProcessingCondition;
import com.hr.core.data.model.entity.inquiry.ProcessorStatus;
import com.hr.core.data.repository.processor.InquiryProcessorRepository;
import com.hr.core.data.repository.processor.InquiryProcessorTaskRepository;
import com.hr.inquiry.domain.inquiry.service.InquiryService;
import com.hr.inquiry.domain.processor.dto.request.ProcessorExecutionRequest;
import com.hr.inquiry.domain.processor.dto.response.ProcessorAnalysisResponse;
import com.hr.inquiry.domain.processor.dto.response.ProcessorExecutionResponse;
import com.hr.inquiry.domain.processor.dto.response.ProcessorResultResponse;
import com.hr.inquiry.domain.processor.dto.response.ProcessorTaskResponse;
import com.hr.inquiry.domain.processor.dto.response.ProcessorWorkResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 저장된 문의 작업 차수의 상태·조건·수행 결과를 화면에 제공한다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ProcessorService {
    private final InquiryProcessorRepository inquiryProcessorRepository;
    private final InquiryProcessorTaskRepository inquiryProcessorTaskRepository;
    private final InquiryService inquiryService;
    private final AgentExecutionRepository agentExecutionRepository;
    private final AgentSessionMessageRepository agentSessionMessageRepository;
    private final ObjectMapper objectMapper;

    /**
     * 작업 차수 목록 조회
     */
    @Transactional(readOnly = true)
    public List<ProcessorWorkResponse> workNos(Long inquiryId) {
        // 존재하는 문의의 차수만 조회한다.
        inquiryService.inquiry(inquiryId);

        // 선택 목록에는 차수 요약만 제공한다.
        return inquiryProcessorRepository.findByInquiry_IdOrderByWorkNoDesc(inquiryId)
                .stream().map(ProcessorWorkResponse::from).toList();
    }

    /**
     * 분석 결과 조회
     */
    @Transactional(readOnly = true)
    public ProcessorAnalysisResponse analysis(Long processorId) {
        // 해당 차수와 문의를 함께 확인한다.
        InquiryProcessor processor = processor(processorId);

        // 작업 차수 상태와 AI 실행 상태는 각각의 저장 값으로 표시한다.
        String aiStatus = agentExecutionRepository.findFirstByInquiryProcessor_IdAndExecutionTypeOrderByCreatedAtDescIdDesc(processorId, "ANALYSIS")
                .map(AgentExecution::getStatus).orElse(null);

        // 선택 차수에 저장한 가장 최근 보고서만 표시한다.
        AgentSessionMessage report = agentSessionMessageRepository
                .findFirstByAgentExecution_InquiryProcessor_IdAndMessageTypeAndRoleOrderByCreatedAtDescIdDesc(
                        processorId, "ANALYSIS", "ASSISTANT").orElse(null);

        if (report == null) {
            return ProcessorAnalysisResponse.from(processor, aiStatus, null, null, null, null, Map.of());
        }

        // 요약이 없는 기존 보고서도 원문을 표시한다.
        JsonNode data = analysisData(report);
        return ProcessorAnalysisResponse.from(processor, aiStatus, report.getCreatedAt(), report.getContent(),
                data.path("summary").asText(null), data.path("cause").asText(null), taskTypes(data.path("tasks")));
    }

    /**
     * 작업 실행 정보 조회
     */
    @Transactional(readOnly = true)
    public ProcessorExecutionResponse execution(Long processorId) {
        // 해당 차수와 문의를 함께 확인한다.
        InquiryProcessor processor = processor(processorId);

        // 작업 목록은 Entity 대신 응답 DTO로 전달한다.
        List<ProcessorTaskResponse> tasks = inquiryProcessorTaskRepository
                .findByInquiryProcessor_IdAndUseYnTrueOrderBySortOrderAscIdAsc(processorId)
                .stream().map(ProcessorTaskResponse::from).toList();

        // 저장된 조건이 없으면 전역 기본 선택값을 적용한다.
        List<String> conditions = processor.getConditions() == null
                ? ProcessingCondition.defaults() : processor.getConditions();

        // 저장 조건과 작업 상태를 함께 반환한다.
        return ProcessorExecutionResponse.from(processor, tasks, conditions);
    }

    /**
     * 처리 결과 조회
     */
    @Transactional(readOnly = true)
    public ProcessorResultResponse result(Long processorId) {
        // 해당 차수와 문의를 함께 확인한다.
        InquiryProcessor processor = processor(processorId);

        // 결과가 없는 차수도 현재 처리 상태를 반환한다.
        return ProcessorResultResponse.from(processor);
    }

    /**
     * 작업 실행 조건 수정
     */
    @Transactional
    public void updateExecution(ProcessorExecutionRequest request) {
        // 변경할 차수가 존재하는지 확인한다.
        InquiryProcessor processor = processor(request.getProcessorId());

        // 문의 담당 범위와 답변 상태를 확인한다.
        inquiryService.validateProcessorChange(processor.getInquiry().getId());

        // 실행 준비 중에만 조건을 바꿀 수 있다.
        if (processor.getStatus() != ProcessorStatus.READY) {
            throw new ConflictException("실행 준비 중인 작업만 수정할 수 있음");
        }

        // 정의되지 않은 조건 코드를 저장하지 않는다.
        if (request.getConditions().stream().anyMatch(code -> !ProcessingCondition.contains(code))) {
            throw new BadRequestException("올바르지 않은 처리 조건");
        }

        if (request.getSelectedTaskIds() != null) {
            updateTaskSelection(processor.getId(), request.getSelectedTaskIds());
        }

        // 중복 코드를 제거한 현재 선택 목록만 저장한다.
        processor.updateExecution(request.getConditions().stream().distinct().toList(), request.getContent());
    }

    /**
     * 분석 요약 데이터 조회
     */
    private JsonNode analysisData(AgentSessionMessage report) {

        if (report.getStructuredData() != null && !report.getStructuredData().isBlank()) {
            try {
                return objectMapper.readTree(report.getStructuredData());
            } catch (JsonProcessingException exception) {
                log.warn("분석 요약 형식 오류. messageId={}", report.getId());
            }
        }

        return objectMapper.createObjectNode();
    }

    /**
     * 예상 작업 유형 조회
     */
    private Map<Integer, String> taskTypes(JsonNode tasks) {
        Map<Integer, String> types = new HashMap<>();

        for (JsonNode task : tasks) {
            // 작업 유형이 없는 과거 보고서는 빈 칸으로 표시한다.
            int order = task.path("sortOrder").asInt(0);
            String type = task.path("type").asText("");

            if (order > 0 && !type.isBlank()) {
                types.put(order, type);
            }
        }

        return types;
    }

    /**
     * 예상 작업 선택 저장
     */
    private void updateTaskSelection(Long processorId, List<Long> selectedTaskIds) {
        // 같은 차수에 속한 활성 작업만 수정한다.
        List<InquiryProcessorTask> tasks = inquiryProcessorTaskRepository
                .findByInquiryProcessor_IdAndUseYnTrueOrderBySortOrderAscIdAsc(processorId);
        Set<Long> selectedIds = new HashSet<>(selectedTaskIds);

        if (!tasks.stream().map(InquiryProcessorTask::getId).toList().containsAll(selectedIds)) {
            throw new BadRequestException("선택한 차수에 속하지 않은 예상 작업");
        }

        // 작업 순서를 유지하고 선택 상태만 바꾼다.
        tasks.forEach(task -> task.select(selectedIds.contains(task.getId()), task.getSortOrder()));
    }

    /**
     * 작업 차수 조회
     */
    private InquiryProcessor processor(Long processorId) {
        // 요청한 차수를 조회한다.
        InquiryProcessor processor = inquiryProcessorRepository.findById(processorId)
                .orElseThrow(DataNotFoundException::new);

        // 참조한 문의가 있는 차수만 화면에 노출한다.
        inquiryService.inquiry(processor.getInquiry().getId());

        return processor;
    }
}
