package com.hr.ai.domain.agentaccount.processor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.ai.cli.codex.CodexCli;
import com.hr.ai.domain.agentaccount.dto.AgentAuthSnapshot;
import com.hr.ai.domain.agentaccount.dto.AgentCategoryDto;
import com.hr.ai.domain.agentaccount.dto.AgentDeviceCode;
import com.hr.ai.domain.agentaccount.dto.AgentUsageSnapshot;
import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.dto.response.CategoryAnalysisResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.core.data.model.entity.agent.AgentType;
import com.hr.core.global.exception.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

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
    public AgentResponse<Long> inquiryCategoryAnalysis(String accessToken, Long projectId, String sessionId, String workDirectory,
                                                       List<AgentCategoryDto> categories, String title, String contents, String addContents) {
        try {
            // 선택 가능한 분류만 전달해 AI가 임의의 ID를 만들지 않게 한다.
            String prompt = resource("agent/prompt/category-analysis.md")
                    .replace("{{categories}}", objectMapper.writeValueAsString(categories))
                    .replace("{{title}}", title == null ? "" : title)
                    .replace("{{contents}}", contents == null ? "" : contents)
                    .replace("{{addContents}}", addContents == null ? "" : addContents);

            // 공통 프로젝트 카테고리 세션을 이어서 판정한다.
            AgentResponse<CategoryAnalysisResponse> result = codexCli.analyzeCategory(accessToken, projectId,
                    sessionId, workDirectory, prompt, resource("agent/schema/category-analysis.json"));
            return AgentResponse.<Long>builder()
                    .sessionId(result.getSessionId())
                    .data(result.getData().getCategoryId())
                    .inputTokens(result.getInputTokens())
                    .cachedInputTokens(result.getCachedInputTokens())
                    .outputTokens(result.getOutputTokens())
                    .build();
        } catch (JsonProcessingException exception) {
            throw new ServiceUnavailableException("문의 카테고리 입력 생성 실패");
        }
    }

    /**
     * 문의 최초 분석
     */
    @Override
    public AgentResponse<InquiryAnalysisResponse> inquiryAnalysis(String accessToken, Long inquiryId,
                                                                  String sessionId, String workDirectory,
                                                                  String title, String contents,
                                                                  String addContents) {
        // 분석 지침은 배포된 리소스 파일에서 읽어 동일한 양식을 적용한다.
        String template = resource("agent/prompt/inquiry-analysis.md");
        String schema = resource("agent/schema/inquiry-analysis.json");

        // 문의 내용과 추가 확인 내용을 지정된 위치에만 넣는다.
        String prompt = template.replace("{{inquiryId}}", inquiryId.toString())
                .replace("{{title}}", title == null ? "" : title)
                .replace("{{contents}}", contents == null ? "" : contents)
                .replace("{{addContents}}", addContents == null ? "" : addContents);

        // 모델 프로바이더 설정과 콘솔 입출력은 외부 API 클래스에서 처리한다.
        return codexCli.analyze(accessToken, inquiryId, sessionId, workDirectory, prompt, schema);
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
