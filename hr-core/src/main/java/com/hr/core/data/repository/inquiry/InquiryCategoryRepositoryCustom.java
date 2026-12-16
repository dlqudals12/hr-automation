package com.hr.core.data.repository.inquiry;

import com.hr.core.data.dto.response.InquiryCategoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 관리 화면의 분류 목록과 총 건수를 같은 조건으로 조회한다.
 */
public interface InquiryCategoryRepositoryCustom {
    Page<InquiryCategoryResponse> search(String keyword, Boolean useYn, Pageable pageable);
}
