package com.hr.inquiry.domain.inquiry.mapper;

import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.inquiry.InquiryHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * 문의 업무 컬럼을 이력 스냅샷으로 매핑한다.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface InquiryHistoryMapper {

    /**
     * 문의 이력 생성
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "inquiryId", source = "inquiry.id")
    @Mapping(target = "projectId", source = "inquiry.project.id")
    @Mapping(target = "customerManagerId", source = "inquiry.customerManager.id")
    @Mapping(target = "inquiryCategoryId", source = "inquiry.inquiryCategory.id")
    @Mapping(target = "userId", source = "inquiry.user.id")
    @Mapping(target = "replyUserId", source = "inquiry.replyUser.id")
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    InquiryHistory toHistory(Inquiry inquiry, Long inquiryProcessorId, String historyType, String description);
}
