package com.hr.ai.domain.agentaccount.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 현재 분석 보고서에 반영할 변경 항목을 전달한다.
 */
@Getter
@Setter
public class InquiryReanalysisResponse {

    private String summary;
    private String cause;
    private List<Section> sections;
    private List<InquiryAnalysisResponse.TaskDto> tasks;

    @Getter
    @Setter
    public static class Section {

        private String heading;
        private String content;
    }
}
