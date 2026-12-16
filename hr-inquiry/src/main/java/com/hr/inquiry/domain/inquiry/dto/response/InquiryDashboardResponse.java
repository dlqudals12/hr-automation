package com.hr.inquiry.domain.inquiry.dto.response;

import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import com.hr.core.data.dto.response.InquiryListResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Builder;

import java.util.List;
import java.util.Map;

/**
 * 한 번의 대시보드 요청에 상태 건수와 목록 미리보기를 담는다.
 */
@Getter
@Builder
@Schema(description = "문의 대시보드 응답")
public class InquiryDashboardResponse {
    @Schema(description = "문의 상태별 전체 건수")
    private final Map<InquiryStatus, Long> statusCounts;
    @Schema(description = "내 처리 중 문의 미리보기")
    private final List<InquiryListResponse> myPendingInquiries;
    @Schema(description = "담당 그룹 처리 중 문의 미리보기")
    private final List<InquiryListResponse> groupPendingInquiries;
    @Schema(description = "최근 문의 미리보기")
    private final List<InquiryListResponse> recentInquiries;
}
