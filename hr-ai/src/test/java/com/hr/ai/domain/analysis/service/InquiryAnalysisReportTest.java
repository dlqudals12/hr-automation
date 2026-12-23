package com.hr.ai.domain.analysis.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryReanalysisResponse;
import com.hr.core.global.exception.AnalysisException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InquiryAnalysisReportTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void mergesChangedPerspectiveWithoutReplacingUnchangedSectionsOrTasks() throws Exception {
        InquiryAnalysisResponse previous = new InquiryAnalysisResponse();
        previous.setSummary("기존 요약");
        previous.setTasks(List.of(new InquiryAnalysisResponse.TaskDto()));
        previous.setReport("""
                ## 1. 업무 해석

                유지할 설명

                ~~~md
                ## 예시 제목
                ~~~

                ## 2. 원인 분석

                기존 원인

                ## 3. 예상 작업 목록

                - 기존 작업
                """);
        InquiryReanalysisResponse changes = objectMapper.readValue("""
                {"summary":null,"cause":"재현 조건 확인","sections":[
                  {"heading":"2. 원인 분석","content":"새 재현 조건을 반영한 원인"}
                ],"tasks":null}
                """, InquiryReanalysisResponse.class);

        InquiryAnalysisResponse report = InquiryAnalysisReport.merge(previous, changes);

        assertThat(report.getSummary()).isEqualTo("기존 요약");
        assertThat(report.getCause()).isEqualTo("재현 조건 확인");
        assertThat(report.getTasks()).isSameAs(previous.getTasks());
        assertThat(report.getReport()).isEqualTo(previous.getReport().replace("기존 원인", "새 재현 조건을 반영한 원인"));
        assertThat(previous.getReport()).contains("기존 원인");
    }

    @Test
    void appliesReplacementTasksToBothStructuredDataAndMarkdown() throws Exception {
        InquiryAnalysisResponse previous = new InquiryAnalysisResponse();
        previous.setReport("## 8. 예상 작업 목록\n\n- 기존 작업");
        InquiryReanalysisResponse changes = objectMapper.readValue("""
                {"summary":null,"cause":null,"sections":[],"tasks":[
                  {"sortOrder":1,"type":"검증 수행","content":"새 재현 조건 확인"}
                ]}
                """, InquiryReanalysisResponse.class);

        InquiryAnalysisResponse report = InquiryAnalysisReport.merge(previous, changes);

        assertThat(report.getReport()).contains("- **[검증 수행]** 새 재현 조건 확인").doesNotContain("기존 작업");
        assertThat(report.getTasks()).extracting(InquiryAnalysisResponse.TaskDto::getContent)
                .containsExactly("새 재현 조건 확인");

        changes.setTasks(List.of());
        InquiryAnalysisResponse cleared = InquiryAnalysisReport.merge(report, changes);
        assertThat(cleared.getReport()).contains("## 8. 예상 작업 목록\n\n없음").doesNotContain("새 재현 조건 확인");
        assertThat(cleared.getTasks()).isEmpty();
    }

    @Test
    void rejectsChangesToAnUnknownSection() throws Exception {
        InquiryAnalysisResponse previous = new InquiryAnalysisResponse();
        previous.setReport("## 1. 업무 해석\n\n기존 설명");
        InquiryReanalysisResponse changes = objectMapper.readValue("""
                {"summary":null,"cause":null,"sections":[{"heading":"잘못된 절","content":"새 설명"}],"tasks":null}
                """, InquiryReanalysisResponse.class);

        assertThatThrownBy(() -> InquiryAnalysisReport.merge(previous, changes))
                .isInstanceOf(AnalysisException.class);
    }
}
