package com.hr.ai.domain.analysis.mapper;

import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import com.hr.core.data.model.entity.inquiry.InquiryProcessorTask;
import com.hr.core.data.model.entity.inquiry.InquiryProcessorTaskHistory;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-22T14:55:43+0900",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (JetBrains s.r.o.)"
)
@Component
public class InquiryProcessorTaskHistoryMapperImpl implements InquiryProcessorTaskHistoryMapper {

    @Override
    public InquiryProcessorTaskHistory toHistory(InquiryProcessorTask task, String historyType, String description) {
        if ( task == null && historyType == null && description == null ) {
            return null;
        }

        InquiryProcessorTaskHistory.InquiryProcessorTaskHistoryBuilder inquiryProcessorTaskHistory = InquiryProcessorTaskHistory.builder();

        if ( task != null ) {
            inquiryProcessorTaskHistory.inquiryProcessorTaskId( task.getId() );
            inquiryProcessorTaskHistory.inquiryProcessorId( taskInquiryProcessorId( task ) );
            inquiryProcessorTaskHistory.content( task.getContent() );
            inquiryProcessorTaskHistory.selectedYn( task.getSelectedYn() );
            inquiryProcessorTaskHistory.status( task.getStatus() );
            inquiryProcessorTaskHistory.sortOrder( task.getSortOrder() );
            inquiryProcessorTaskHistory.startedAt( task.getStartedAt() );
            inquiryProcessorTaskHistory.completedAt( task.getCompletedAt() );
            inquiryProcessorTaskHistory.useYn( task.getUseYn() );
        }
        inquiryProcessorTaskHistory.historyType( historyType );
        inquiryProcessorTaskHistory.description( description );

        return inquiryProcessorTaskHistory.build();
    }

    private Long taskInquiryProcessorId(InquiryProcessorTask inquiryProcessorTask) {
        InquiryProcessor inquiryProcessor = inquiryProcessorTask.getInquiryProcessor();
        if ( inquiryProcessor == null ) {
            return null;
        }
        return inquiryProcessor.getId();
    }
}
