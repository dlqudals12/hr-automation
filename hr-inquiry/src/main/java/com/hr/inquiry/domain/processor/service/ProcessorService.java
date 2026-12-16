package com.hr.inquiry.domain.processor.service;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 저장된 문의 작업 차수의 상태·조건·수행 결과를 화면에 제공한다.
 */
@Service
@RequiredArgsConstructor
public class ProcessorService {
    private final InquiryProcessorRepository inquiryProcessorRepository;
    private final InquiryProcessorTaskRepository inquiryProcessorTaskRepository;
    private final InquiryService inquiryService;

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
     * 분석 상태 조회
     */
    @Transactional(readOnly = true)
    public ProcessorAnalysisResponse analysis(Long processorId) {
        // 해당 차수와 문의를 함께 확인한다.
        InquiryProcessor processor = processor(processorId);

        // 보고서 본문은 AI 메시지 모델이 소유하므로 차수 상태만 반환한다.
        return ProcessorAnalysisResponse.from(processor);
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

        // 중복 코드를 제거한 현재 선택 목록만 저장한다.
        processor.updateExecution(request.getConditions().stream().distinct().toList(), request.getContent());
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
