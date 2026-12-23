package com.hr.ai.domain.analysis.mapper;

import com.hr.core.data.model.entity.inquiry.InquiryProcessorTask;
import com.hr.core.data.model.entity.inquiry.InquiryProcessorTaskHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * 문의 개별 작업의 현재 컬럼을 이력에 복사한다.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface InquiryProcessorTaskHistoryMapper {

    /**
     * 개별 작업 이력 생성
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "inquiryProcessorTaskId", source = "task.id")
    @Mapping(target = "inquiryProcessorId", source = "task.inquiryProcessor.id")
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    InquiryProcessorTaskHistory toHistory(InquiryProcessorTask task, String historyType, String description);
}
