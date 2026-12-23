package com.hr.ai.domain.analysis.dto;

import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

/**
 * 동일 문의 세션과 작업 차수를 재분석하는 입력이다.
 */
@Getter
@SuperBuilder
public class InquiryReanalysisRequest extends InquiryAnalysisRequest {

    private final Long processorId;
    private final InquiryAnalysisResponse previousReport;
    private final String additionalInstructions;
}
