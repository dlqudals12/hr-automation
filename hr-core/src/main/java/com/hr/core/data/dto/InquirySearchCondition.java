package com.hr.core.data.dto;

import com.hr.core.data.model.entity.inquiry.InquiryScope;
import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

/**
 * 문의 목록의 접근 범위와 검색 조건을 함께 전달한다.
 */
@Getter
@Builder
public class InquirySearchCondition {

    private final InquiryScope scope;
    private final Long userId;
    private final Long groupId;
    private final Long customerId;
    private final Long projectId;
    private final Long categoryId;
    private final Long assigneeId;
    private final InquiryStatus inquiryStatus;
    private final String keyword;
    private final LocalDate receivedFrom;
    private final LocalDate receivedTo;
}
