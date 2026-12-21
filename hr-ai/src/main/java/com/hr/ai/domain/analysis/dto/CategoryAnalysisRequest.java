package com.hr.ai.domain.analysis.dto;

import com.hr.ai.domain.agentaccount.dto.AgentCategoryDto;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 카테고리 판정 대상과 선택 가능한 분류를 전달한다.
 */
@Getter
@SuperBuilder
public class CategoryAnalysisRequest extends AnalysisRequest {

    private final Long projectId;
    private final List<AgentCategoryDto> categories;
}
