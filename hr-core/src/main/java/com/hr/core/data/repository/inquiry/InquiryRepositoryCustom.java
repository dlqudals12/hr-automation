package com.hr.core.data.repository.inquiry;

import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import com.hr.core.data.model.entity.inquiry.InquiryScope;
import com.hr.core.data.dto.response.InquiryListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Map;

/**
 * 접근 가능한 프로젝트 안에서 문의 목록과 전체 건수를 검색한다.
 */
public interface InquiryRepositoryCustom {

    Page<InquiryListResponse> search(InquiryScope scope, Long userId, Long groupId,
                                     Long projectId, InquiryStatus inquiryStatus, String keyword, Pageable pageable);

    Map<InquiryStatus, Long> statusCounts();
}
