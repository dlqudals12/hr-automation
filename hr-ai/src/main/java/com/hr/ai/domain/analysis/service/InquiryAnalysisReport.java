package com.hr.ai.domain.analysis.service;

import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryReanalysisResponse;
import com.hr.core.global.exception.AnalysisException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 저장된 Markdown 보고서에 재분석 변경 항목을 적용한다.
 */
final class InquiryAnalysisReport {

    private static final Pattern MARKDOWN_LINE = Pattern.compile(
            "(?m)^ {0,3}(?:([`]{3,}|~{3,})(.*)|##[ \t]+(.+))$");
    private static final Pattern TASK_HEADING = Pattern.compile("(?:\\d+[.)]\\s+)?예상 작업 목록");

    private InquiryAnalysisReport() {
    }

    /**
     * 재분석 결과 병합
     */
    static InquiryAnalysisResponse merge(InquiryAnalysisResponse previous, InquiryReanalysisResponse changes) {

        if (changes == null || changes.getSections() == null) {
            throw new AnalysisException("AI 재분석 변경 항목 형식 오류");
        }

        // 변경되지 않은 요약, 원인, 작업 목록을 다음 보고서에 이어 넣는다.
        InquiryAnalysisResponse report = new InquiryAnalysisResponse();
        report.setSummary(changes.getSummary() == null ? previous.getSummary() : changes.getSummary());
        report.setCause(changes.getCause() == null ? previous.getCause() : changes.getCause());
        report.setTasks(changes.getTasks() == null ? previous.getTasks() : changes.getTasks());
        report.setReport(mergeMarkdown(previous.getReport(), changes));
        return report;
    }

    /**
     * 변경 절과 예상 작업 목록 적용
     */
    private static String mergeMarkdown(String previous, InquiryReanalysisResponse changes) {
        Map<String, String> replacements = new HashMap<>();

        for (InquiryReanalysisResponse.Section section : changes.getSections()) {

            if (section == null || section.getHeading() == null || section.getContent() == null
                    || TASK_HEADING.matcher(section.getHeading()).matches()
                    || !headings(section.getContent()).isEmpty()
                    || replacements.putIfAbsent(section.getHeading(), section.getContent()) != null) {
                throw new AnalysisException("AI 재분석 보고서 절 형식 오류");
            }
        }

        // 작업 목록은 구조화 데이터에서만 받아 Markdown과 목록 화면의 내용을 맞춘다.
        String tasks = changes.getTasks() == null ? null : taskMarkdown(changes.getTasks());
        List<MatchResult> headings = headings(previous);
        StringBuilder report = new StringBuilder();
        int cursor = 0;

        for (int index = 0; index < headings.size(); index++) {
            MatchResult heading = headings.get(index);
            String title = heading.group(3).strip();
            boolean taskSection = TASK_HEADING.matcher(title).matches();
            String replacement = taskSection ? tasks : replacements.remove(title);

            if (replacement != null) {
                // 원본 제목과 변경하지 않은 절은 저장된 Markdown 그대로 유지한다.
                report.append(previous, cursor, heading.end()).append("\n\n")
                        .append(replacement.strip()).append("\n\n");
                cursor = index + 1 == headings.size() ? previous.length() : headings.get(index + 1).start();
            }

            if (taskSection) {
                tasks = null;
            }
        }

        if (!replacements.isEmpty()) {
            throw new AnalysisException("기존 보고서에 없는 절을 변경할 수 없음");
        }

        // 작업 목록 절이 없던 기존 보고서도 새 작업 목록을 포함할 수 있다.
        report.append(previous, cursor, previous.length());

        if (tasks != null) {
            return report.toString().stripTrailing() + "\n\n## 예상 작업 목록\n\n" + tasks;
        }

        return report.toString();
    }

    /**
     * Markdown 2단계 절 위치 확인
     */
    private static List<MatchResult> headings(String markdown) {
        List<MatchResult> headings = new ArrayList<>();
        Matcher lines = MARKDOWN_LINE.matcher(markdown);
        String fence = null;

        while (lines.find()) {
            String marker = lines.group(1);

            if (marker != null) {
                // 코드 블록 내부의 Markdown 예시는 실제 보고서 절에서 제외한다.
                if (fence == null) {
                    fence = marker;
                } else if (marker.startsWith(fence) && lines.group(2).isBlank()) {
                    fence = null;
                }
            } else if (fence == null) {
                headings.add(lines.toMatchResult());
            }
        }

        return headings;
    }

    /**
     * 예상 작업 Markdown 생성
     */
    private static String taskMarkdown(List<InquiryAnalysisResponse.TaskDto> tasks) {

        for (int index = 0; index < tasks.size(); index++) {
            InquiryAnalysisResponse.TaskDto task = tasks.get(index);

            if (task == null || !Integer.valueOf(index + 1).equals(task.getSortOrder())
                    || task.getType() == null || task.getType().isBlank()
                    || task.getContent() == null || task.getContent().isBlank()) {
                throw new AnalysisException("AI 재분석 예상 작업 형식 오류");
            }
        }

        return tasks.isEmpty() ? "없음" : tasks.stream()
                .map(task -> "- **[" + task.getType() + "]** " + task.getContent())
                .collect(Collectors.joining("\n"));
    }
}
