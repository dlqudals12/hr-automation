package com.hr.ai.domain.analysis.dto;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

/**
 * 문의 분석과 카테고리 분석의 공통 실행 입력이다.
 */
@Getter
@SuperBuilder
public abstract class AnalysisRequest {

    private final String accessToken;
    private final String sessionId;
    private final String workDirectory;
    private final String title;
    private final String contents;
    private final String addContents;
}
