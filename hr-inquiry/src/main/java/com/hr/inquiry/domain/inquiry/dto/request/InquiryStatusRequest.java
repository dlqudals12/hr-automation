package com.hr.inquiry.domain.inquiry.dto.request;

import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

/**
 * 사용자가 명시적으로 요청한 문의 상태 변경 값이다.
 */
@Getter
public class InquiryStatusRequest {

    @NotNull
    private InquiryStatus inquiryStatus;
}
