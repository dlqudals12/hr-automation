package com.hr.ai.domain.agentaccount.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class InquiryAnalysisResponse {

    private String summary;
    private String cause;
    private String report;
    private List<TaskDto> tasks;

    @Getter
    @Setter
    public static class TaskDto {

        private Integer sortOrder;
        private String type;
        private String content;

    }
}
