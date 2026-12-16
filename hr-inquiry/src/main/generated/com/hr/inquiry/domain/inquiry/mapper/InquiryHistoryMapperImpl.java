package com.hr.inquiry.domain.inquiry.mapper;

import com.hr.core.data.model.entity.customer.CustomerManager;
import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.inquiry.InquiryCategory;
import com.hr.core.data.model.entity.inquiry.InquiryHistory;
import com.hr.core.data.model.entity.project.Project;
import com.hr.core.data.model.entity.user.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-16T14:34:13+0900",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (JetBrains s.r.o.)"
)
@Component
public class InquiryHistoryMapperImpl implements InquiryHistoryMapper {

    @Override
    public InquiryHistory toHistory(Inquiry inquiry, Long inquiryProcessorId, String historyType, String description) {
        if ( inquiry == null && inquiryProcessorId == null && historyType == null && description == null ) {
            return null;
        }

        InquiryHistory.InquiryHistoryBuilder inquiryHistory = InquiryHistory.builder();

        if ( inquiry != null ) {
            inquiryHistory.inquiryId( inquiry.getId() );
            inquiryHistory.projectId( inquiryProjectId( inquiry ) );
            inquiryHistory.customerManagerId( inquiryCustomerManagerId( inquiry ) );
            inquiryHistory.inquiryCategoryId( inquiryInquiryCategoryId( inquiry ) );
            inquiryHistory.userId( inquiryUserId( inquiry ) );
            inquiryHistory.replyUserId( inquiryReplyUserId( inquiry ) );
            inquiryHistory.externalCommunityId( inquiry.getExternalCommunityId() );
            inquiryHistory.title( inquiry.getTitle() );
            inquiryHistory.content( inquiry.getContent() );
            inquiryHistory.inquiryStatus( inquiry.getInquiryStatus() );
            inquiryHistory.replyContent( inquiry.getReplyContent() );
            inquiryHistory.repliedAt( inquiry.getRepliedAt() );
            inquiryHistory.completedAt( inquiry.getCompletedAt() );
            inquiryHistory.useYn( inquiry.getUseYn() );
        }
        inquiryHistory.inquiryProcessorId( inquiryProcessorId );
        inquiryHistory.historyType( historyType );
        inquiryHistory.description( description );

        return inquiryHistory.build();
    }

    private Long inquiryProjectId(Inquiry inquiry) {
        Project project = inquiry.getProject();
        if ( project == null ) {
            return null;
        }
        return project.getId();
    }

    private Long inquiryCustomerManagerId(Inquiry inquiry) {
        CustomerManager customerManager = inquiry.getCustomerManager();
        if ( customerManager == null ) {
            return null;
        }
        return customerManager.getId();
    }

    private Long inquiryInquiryCategoryId(Inquiry inquiry) {
        InquiryCategory inquiryCategory = inquiry.getInquiryCategory();
        if ( inquiryCategory == null ) {
            return null;
        }
        return inquiryCategory.getId();
    }

    private Long inquiryUserId(Inquiry inquiry) {
        User user = inquiry.getUser();
        if ( user == null ) {
            return null;
        }
        return user.getId();
    }

    private Long inquiryReplyUserId(Inquiry inquiry) {
        User replyUser = inquiry.getReplyUser();
        if ( replyUser == null ) {
            return null;
        }
        return replyUser.getId();
    }
}
