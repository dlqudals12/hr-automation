package com.hr.inquiry.data.repository.inquiry;

import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import com.hr.core.data.model.entity.inquiry.SourceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Set;
import java.util.Map;

/**
 * 권한으로 제한된 고객사 목록과 선택 필터를 QueryDSL로 검색하는 계약이다.
 */
public interface InquiryRepositoryCustom {
    Page<Inquiry> search(Set<Long> customerIds, Long customerId, InquiryStatus status,
                         SourceType sourceType, String keyword, Pageable pageable);

    /**
     * 접근 가능한 고객사와 선택한 고객사에 속한 문의를 상태별로 집계한다.
     */
    Map<InquiryStatus, Long> countByStatus(Set<Long> customerIds, Long customerId);
}
