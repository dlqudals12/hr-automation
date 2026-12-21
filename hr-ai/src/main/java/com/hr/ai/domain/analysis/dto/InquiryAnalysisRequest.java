package com.hr.ai.domain.analysis.dto;

import com.hr.core.data.model.entity.agent.AgentType;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

/**
 * 문의 분석 대상 식별자를 공통 실행 입력과 함께 전달한다.
 */
@Getter
@SuperBuilder
public class InquiryAnalysisRequest extends AnalysisRequest {

    private final Long inquiryId;
    private final String companyInstructions;
    private final AgentType agentType;
    
}
