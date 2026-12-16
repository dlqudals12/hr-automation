package com.hr.ai.domain.analysis.dto;

import lombok.Builder;
import lombok.Getter;

/**
 * 분석 호출 전 저장한 세션과 실행의 식별자를 전달한다.
 */
@Getter
@Builder
public class AnalysisRun {

    private Long sessionId;
    private String externalSessionId;
    private Long executionId;
}
