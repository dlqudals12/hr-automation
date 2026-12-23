package com.hr.ai.domain.agentaccount.processor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hr.ai.cli.codex.CodexCli;
import com.hr.ai.domain.agentaccount.dto.AgentAuthSnapshot;
import com.hr.ai.domain.agentaccount.dto.AgentDeviceCode;
import com.hr.ai.domain.agentaccount.dto.AgentUsageSnapshot;
import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.dto.response.CategoryAnalysisResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryReanalysisResponse;
import com.hr.ai.domain.analysis.dto.CategoryAnalysisRequest;
import com.hr.ai.domain.analysis.dto.InquiryAnalysisRequest;
import com.hr.ai.domain.analysis.dto.InquiryReanalysisRequest;
import com.hr.core.data.model.entity.agent.AgentType;
import com.hr.core.global.exception.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.function.Consumer;

/**
 * Codex 계정 인증과 문의 분석을 공통 Agent 계약에 연결한다.
 */
@Component
@RequiredArgsConstructor
public class CodexAgentProcessor implements AgentProcessor {

    private final CodexCli codexCli;
    private final ObjectMapper objectMapper;

    /**
     * Agent 유형 조회
     */
    @Override
    public AgentType agentType() {
        return AgentType.CODEX;
    }

    /**
     * Codex 인증 시작
     */
    @Override
    public AgentDeviceCode start(Path accountHome) {
        return codexCli.start(accountHome);
    }

    /**
     * Codex 인증 정보 확인
     */
    @Override
    public AgentAuthSnapshot inspect(Path accountHome, LocalDateTime authStartedAt) {
        return codexCli.inspect(accountHome, authStartedAt);
    }

    /**
     * Codex 사용량 조회
     */
    @Override
    public AgentUsageSnapshot usage(Path accountHome, String accountId) {
        return codexCli.read(accountHome, accountId);
    }

    /**
     * 문의 카테고리 분석
     */
    @Override
    public AgentResponse<Long> inquiryCategoryAnalysis(CategoryAnalysisRequest request) {
        try {
            // 선택 가능한 분류만 전달해 AI가 임의의 ID를 만들지 않게 한다.
            String prompt = resource("agent/prompt/category-analysis.md")
                    .replace("{{categories}}", objectMapper.writeValueAsString(request.getCategories()))
                    .replace("{{title}}", request.getTitle() == null ? "" : request.getTitle())
                    .replace("{{contents}}", request.getContents() == null ? "" : request.getContents())
                    .replace("{{addContents}}", request.getAddContents() == null ? "" : request.getAddContents());

            // 공통 프로젝트 카테고리 세션을 이어서 판정한다.
            AgentResponse<CategoryAnalysisResponse> result = codexCli.analyzeCategory(request.getAccessToken(),
                    request.getProjectId(), request.getSessionId(), request.getWorkDirectory(), prompt,
                    resource("agent/schema/category-analysis.json"));

            return AgentResponse.<Long>builder()
                    .sessionId(result.getSessionId())
                    .data(result.getData().getCategoryId())
                    .inputTokens(result.getInputTokens())
                    .cachedInputTokens(result.getCachedInputTokens())
                    .outputTokens(result.getOutputTokens())
                    .accountUsage(result.getAccountUsage())
                    .build();
        } catch (JsonProcessingException exception) {
            throw new ServiceUnavailableException("문의 카테고리 입력 생성 실패");
        }
    }

    /**
     * 문의 최초 분석
     */
    @Override
    public AgentResponse<InquiryAnalysisResponse> inquiryAnalysis(InquiryAnalysisRequest request) {
        // 기본 분석 양식과 응답 스키마를 배포 리소스에서 읽는다.
        String template = resource("agent/prompt/inquiry-analysis.md");
        String schema = resource("agent/schema/inquiry-analysis.json");

        // 문의 내용과 추가 확인 내용을 지정된 위치에만 넣는다.
        String prompt = template.replace("{{inquiryId}}", request.getInquiryId().toString())
                .replace("{{title}}", request.getTitle() == null ? "" : request.getTitle())
                .replace("{{contents}}", request.getContents() == null ? "" : request.getContents())
                .replace("{{addContents}}", request.getAddContents() == null ? "" : request.getAddContents());

        // 저장된 지침은 문의 본문과 구분해 분석 규칙 뒤에 배치한다.
        if (request.getCompanyInstructions() != null && !request.getCompanyInstructions().isBlank()) {
            prompt += "\n\n## 7. 회사 적용 지침\n\n" + request.getCompanyInstructions();
        }

        // 모델 프로바이더 설정과 콘솔 입출력은 외부 API 클래스에서 처리한다.
        return codexCli.analyze(request.getAccessToken(), request.getInquiryId(), request.getSessionId(),
                request.getWorkDirectory(), prompt, schema);
    }

    /**
     * 현재 작업 차수 재분석
     */
    @Override
    public AgentResponse<InquiryReanalysisResponse> inquiryReanalysis(InquiryReanalysisRequest request) {
        // DB에 저장된 현재 차수의 보고서를 변경 기준으로 전달한다.
        ObjectNode input = objectMapper.createObjectNode();
        input.put("inquiryId", request.getInquiryId().toString());
        input.put("processorId", request.getProcessorId().toString());
        input.put("title", request.getTitle());
        input.put("content", request.getContents());
        input.set("previousReport", objectMapper.valueToTree(request.getPreviousReport()));
        input.put("companyInstructions", request.getCompanyInstructions());

        if (request.getAdditionalInstructions() != null && !request.getAdditionalInstructions().isBlank()) {
            input.put("additionalInstructions", request.getAdditionalInstructions().strip());
        }

        // 재개한 세션의 대화를 참고해 변경된 항목만 받는다.
        String prompt = resource("agent/prompt/inquiry-reanalysis.md").replace("{{input}}", input.toString());
        return codexCli.reanalyze(request.getAccessToken(), request.getInquiryId(), request.getSessionId(),
                request.getWorkDirectory(), prompt, resource("agent/schema/inquiry-reanalysis.json"));
    }

    /**
     * 문의 작업 세션 대화
     */
    @Override
    public AgentResponse<String> chat(InquiryAnalysisRequest request, Consumer<String> onSessionOpened) {
        // 대화와 첨부 경로를 읽기 전용 문의 세션에 전달한다.
        String prompt = "문의 ID: " + request.getInquiryId()
                + "\n문의 제목: " + request.getTitle()
                + "\n문의 원문: " + request.getContents()
                + "\n소스·데이터는 읽기 전용으로 확인하고 최종 답변만 한국어로 작성하세요.\n\n"
                + request.getAddContents();
        return codexCli.chat(request.getAccessToken(), request.getInquiryId(), request.getSessionId(),
                request.getWorkDirectory(), prompt, onSessionOpened);
    }

    /**
     * 인증 프로세스 참조 해제
     */
    @Override
    public void release(Path accountHome) {
        codexCli.release(accountHome);
    }

    /**
     * Codex 인증 취소
     */
    @Override
    public void cancel(Path accountHome) {
        codexCli.cancel(accountHome);
    }

    /**
     * 분석 리소스 조회
     */
    private String resource(String location) {
        try {
            return new ClassPathResource(location).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new ServiceUnavailableException("Codex 분석 리소스 없음");
        }
    }
}
