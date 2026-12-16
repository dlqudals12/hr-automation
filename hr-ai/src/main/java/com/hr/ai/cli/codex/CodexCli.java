package com.hr.ai.cli.codex;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.ai.domain.agentaccount.dto.AgentAuthSnapshot;
import com.hr.ai.domain.agentaccount.dto.AgentDeviceCode;
import com.hr.ai.domain.agentaccount.dto.AgentUsageSnapshot;
import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.dto.response.CategoryAnalysisResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.ai.global.properties.AgentAccountProperties;
import com.hr.core.global.exception.ConflictException;
import com.hr.core.global.exception.ServiceUnavailableException;
import com.hr.core.global.util.PatternUtils;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;

/**
 * Codex App Server에서 인증 계정의 사용량을 조회한다.
 */
@Component
@RequiredArgsConstructor
public class CodexCli {

    private final AgentAccountProperties agentAccountProperties;

    private final ObjectMapper objectMapper;

    private final Map<Path, Process> loginProcesses = new ConcurrentHashMap<>();

    /**
     * Codex Device Code 인증 시작
     */
    public AgentDeviceCode start(Path accountHome) {
        // 동일한 계정 홈에는 한 번에 하나의 인증 프로세스만 둔다.
        Process existing = loginProcesses.get(accountHome);

        if (existing != null && existing.isAlive()) {
            throw new ConflictException("이미 진행 중인 Codex 인증");
        }

        try {
            // 이전 인증 파일을 새 인증 완료 결과로 오인하지 않는다.
            Files.deleteIfExists(accountHome.resolve("auth.json"));
            Process process = command(accountHome, "login", "-c",
                    "cli_auth_credentials_store=\"file\"", "--device-auth").start();
            loginProcesses.put(accountHome, process);

            // 로그인 출력은 완료까지 계속 소비하되 인증 코드만 기다린다.
            CompletableFuture<AgentDeviceCode> codeFuture = new CompletableFuture<>();
            Thread.ofVirtual().name("codex-account-login-output").start(() -> readPrompt(process, codeFuture));
            return codeFuture.get(30, TimeUnit.SECONDS);
        } catch (Exception exception) {
            cancel(accountHome);
            throw new ServiceUnavailableException("Codex 인증 시작 실패");
        }
    }

    /**
     * Codex 인증 정보 확인
     */
    public AgentAuthSnapshot inspect(Path accountHome, LocalDateTime authStartedAt) {
        // Codex가 인증 파일을 기록하기 전에는 완료로 처리하지 않는다.
        Path authFile = accountHome.resolve("auth.json");

        if (!Files.isRegularFile(authFile)) {
            return null;
        }

        try {
            // 이번 인증 요청 이후 기록된 파일만 읽는다.
            if (Files.getLastModifiedTime(authFile).toInstant()
                    .isBefore(authStartedAt.atZone(ZoneId.systemDefault()).toInstant())) {
                return null;
            }

            // 파일 형식뿐 아니라 Codex CLI의 로그인 상태도 확인한다.
            Process status = command(accountHome, "login", "-c",
                    "cli_auth_credentials_store=\"file\"", "status").start();

            if (!status.waitFor(10, TimeUnit.SECONDS)) {
                status.destroyForcibly();
                return null;
            }

            if (status.exitValue() != 0) {
                return null;
            }

            // 인증 비밀값은 내부 전달 객체에만 담는다.
            JsonNode tokens = objectMapper.readTree(authFile.toFile()).path("tokens");
            String accessToken = tokens.path("access_token").asText(null);
            String refreshToken = tokens.path("refresh_token").asText(null);
            String accountId = tokens.path("account_id").asText(null);

            if (accessToken == null || accessToken.isBlank() || refreshToken == null || refreshToken.isBlank()
                    || accountId == null || accountId.isBlank()) {
                return null;
            }

            LocalDateTime checkedAt = LocalDateTime.now();
            return AgentAuthSnapshot.builder()
                    .accountId(accountId)
                    .email(email(tokens.path("id_token").asText(null)))
                    .authType("CHATGPT")
                    .accessToken(accessToken)
                    .accessTokenAt(checkedAt)
                    .refreshToken(refreshToken)
                    .refreshTokenAt(checkedAt)
                    .build();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return null;
        } catch (IOException exception) {
            return null;
        }
    }

    /**
     * 인증 프로세스 참조 해제
     */
    public void release(Path accountHome) {
        loginProcesses.remove(accountHome);
    }

    /**
     * 인증 프로세스 취소
     */
    public void cancel(Path accountHome) {
        Process process = loginProcesses.remove(accountHome);

        if (process != null && process.isAlive()) {
            process.destroyForcibly();
        }
    }

    /**
     * 애플리케이션 종료 시 인증 프로세스 정리
     */
    @PreDestroy
    public void close() {
        for (Path accountHome : loginProcesses.keySet()) {
            cancel(accountHome);
        }
    }

    /**
     * 계정 사용량 조회
     */
    public AgentUsageSnapshot read(Path accountHome, String accountId) {
        // 계정별 인증 파일만 읽도록 별도 홈으로 App Server를 시작한다.
        ProcessBuilder processBuilder = command(accountHome, "app-server", "-c",
                "cli_auth_credentials_store=\"file\"", "--stdio");
        processBuilder.redirectErrorStream(false);
        processBuilder.redirectError(ProcessBuilder.Redirect.DISCARD);
        Process process = null;

        try {
            // 응답을 기다리는 시간만 제한하고 계정 인증 상태는 변경하지 않는다.
            process = processBuilder.start();
            Process startedProcess = process;
            FutureTask<AgentUsageSnapshot> readTask = new FutureTask<>(
                    () -> exchange(startedProcess, accountId));
            Thread.ofVirtual().name("codex-rate-limit-read").start(readTask);
            return readTask.get(15, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ServiceUnavailableException("Codex 사용량 조회 중단");
        } catch (Exception exception) {
            throw new ServiceUnavailableException("Codex 사용량 조회 실패");
        } finally {
            // 단건 조회가 끝나면 계정별 App Server 연결을 종료한다.
            if (process != null) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
            }
        }
    }

    /**
     * 문의 분석 요청
     */
    public AgentResponse<InquiryAnalysisResponse> analyze(String accessToken, Long inquiryId, String sessionId,
                                                          String workDirectory, String prompt, String schema) {
        return analyze(accessToken, "inquiry", inquiryId, sessionId, workDirectory, prompt, schema, InquiryAnalysisResponse.class);
    }

    /**
     * 카테고리 판정 요청
     */
    public AgentResponse<CategoryAnalysisResponse> analyzeCategory(String accessToken, Long projectId, String sessionId,
                                                                   String workDirectory, String prompt, String schema) {
        return analyze(accessToken, "category", projectId, sessionId, workDirectory, prompt, schema, CategoryAnalysisResponse.class);
    }

    /**
     * 구조화 분석 요청
     */
    private <T> AgentResponse<T> analyze(String accessToken, String sessionScope, Long scopeId, String sessionId,
                                         String workDirectory, String prompt, String schema, Class<T> responseType) {
        // 실제 인증 토큰 없이는 모델 요청을 시작하지 않는다.
        if (accessToken == null || accessToken.isBlank()) {
            throw new ServiceUnavailableException("Codex 인증 토큰 없음");
        }

        Process process = null;
        Path schemaFile = null;

        try {
            // 문의별 세션 저장 위치를 고정해 계정 토큰 교체 후에도 차수를 이어 간다.
            Path sessionHome = Path.of(agentAccountProperties.getStorageDir(), "analysis", sessionScope, scopeId.toString())
                    .toAbsolutePath().normalize();
            Files.createDirectories(sessionHome);

            // CLI는 파일 경로로 Schema를 받으므로 실행 동안만 임시 파일을 둔다.
            schemaFile = Files.createTempFile("inquiry-analysis-", ".json");
            Files.writeString(schemaFile, schema, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);

            // 인증값은 명령 인자가 아닌 자식 프로세스 환경으로만 전달한다.
            ProcessBuilder processBuilder = analysisCommand(sessionHome, schemaFile, sessionId);

            processBuilder.directory(Path.of(workDirectory).toFile());
            processBuilder.environment().put("ACCESS_TOKEN", accessToken);

            process = processBuilder.start();

            // 문의 내용은 명령줄이나 로그에 남지 않도록 표준 입력으로 전달한다.
            try (BufferedWriter writer = process.outputWriter()) {
                writer.write(prompt);
                writer.newLine();
            }

            // JSONL 이벤트를 시간 제한 안에서 끝까지 읽는다.
            Process startedProcess = process;

            FutureTask<AgentResponse<T>> resultTask = new FutureTask<>(
                    () -> readAnalysis(startedProcess, sessionId, responseType));

            Thread.ofVirtual().name("codex-inquiry-analysis").start(resultTask);
            AgentResponse<T> result = resultTask.get(
                    agentAccountProperties.getAnalysisTimeoutSeconds(), TimeUnit.SECONDS);

            if (!process.waitFor(5, TimeUnit.SECONDS) || process.exitValue() != 0) {
                throw new ServiceUnavailableException("Codex 문의 분석 실패");
            }

            return result;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ServiceUnavailableException("Codex 문의 분석 중단");
        } catch (Exception exception) {
            throw new ServiceUnavailableException("Codex 문의 분석 실패");
        } finally {
            // 제한 시간 종료와 오류 때도 자식 프로세스와 Schema 파일을 정리한다.
            if (process != null && process.isAlive()) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
            }

            if (schemaFile != null) {
                try {
                    Files.deleteIfExists(schemaFile);
                } catch (IOException ignored) {
                    // 임시 파일 정리 실패는 분석 결과를 바꾸지 않는다.
                }
            }
        }
    }

    /**
     * 분석용 Codex 명령 구성
     */
    private ProcessBuilder analysisCommand(Path sessionHome, Path schemaFile, String sessionId) {
        List<String> arguments = new ArrayList<>();
        arguments.add("exec");
        arguments.add("--json");
        arguments.add("--sandbox");
        arguments.add("read-only");
        arguments.add("--skip-git-repo-check");
        arguments.add("--output-schema");
        arguments.add(schemaFile.toString());
        arguments.add("-C");
        arguments.add(agentAccountProperties.getAnalysisWorkDir());
        arguments.add("-c");
        arguments.add("model_provider=\"openai_chatgpt_plan\"");
        arguments.add("-c");
        arguments.add("model_providers.openai_chatgpt_plan.name=\"ChatGPT plan\"");
        arguments.add("-c");
        arguments.add("model_providers.openai_chatgpt_plan.base_url=\"https://api.openai.com/v1\"");
        arguments.add("-c");
        arguments.add("model_providers.openai_chatgpt_plan.env_key=\"ACCESS_TOKEN\"");
        arguments.add("-c");
        arguments.add("model_providers.openai_chatgpt_plan.wire_api=\"responses\"");
        arguments.add("-c");
        arguments.add("model_providers.openai_chatgpt_plan.requires_openai_auth=false");
        arguments.add("-c");
        arguments.add("model_providers.openai_chatgpt_plan.supports_websockets=false");

        // 지정된 세션이 있으면 기존 Codex 대화를 이어 간다.
        if (sessionId != null && !sessionId.isBlank()) {
            arguments.add("resume");
            arguments.add(sessionId);
        }

        arguments.add("-");
        ProcessBuilder processBuilder = command(sessionHome, arguments.toArray(String[]::new));
        processBuilder.redirectErrorStream(false);
        processBuilder.redirectError(ProcessBuilder.Redirect.DISCARD);
        return processBuilder;
    }

    /**
     * 분석 JSONL 결과 수집
     */
    private <T> AgentResponse<T> readAnalysis(Process process, String previousSessionId, Class<T> responseType)
            throws IOException {
        String sessionId = previousSessionId;
        String answer = null;
        Long inputTokens = null;
        Long cachedInputTokens = null;
        Long outputTokens = null;
        boolean completed = false;

        try (BufferedReader reader = process.inputReader()) {
            String line;

            while ((line = reader.readLine()) != null) {
                JsonNode event = objectMapper.readTree(line);
                String type = event.path("type").asText();

                if ("thread.started".equals(type)) {
                    sessionId = event.path("thread_id").asText(sessionId);
                }

                if ("item.completed".equals(type) && "agent_message".equals(event.path("item").path("type").asText())) {
                    answer = event.path("item").path("text").asText(null);
                }

                if ("turn.completed".equals(type)) {
                    completed = true;
                    JsonNode usage = event.path("usage");
                    inputTokens = usage.path("input_tokens").isNumber() ? usage.path("input_tokens").asLong() : null;
                    cachedInputTokens = usage.path("cached_input_tokens").isNumber()
                            ? usage.path("cached_input_tokens").asLong() : null;
                    outputTokens = usage.path("output_tokens").isNumber() ? usage.path("output_tokens").asLong() : null;
                }

                if ("turn.failed".equals(type) || "error".equals(type)) {
                    throw new IOException("Codex 분석 턴 실패");
                }
            }
        }

        if (!completed || answer == null || answer.isBlank() || sessionId == null || sessionId.isBlank()) {
            throw new IOException("Codex 분석 응답 누락");
        }

        T data = objectMapper.readValue(answer, responseType);
        return AgentResponse.<T>builder()
                .sessionId(sessionId)
                .data(data)
                .inputTokens(inputTokens)
                .cachedInputTokens(cachedInputTokens)
                .outputTokens(outputTokens)
                .build();
    }

    /**
     * App Server 요청 교환
     */
    private AgentUsageSnapshot exchange(Process process, String accountId) throws Exception {
        // 연결마다 initialize와 initialized를 먼저 전달한다.
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                process.getOutputStream(), StandardCharsets.UTF_8));
             BufferedReader reader = new BufferedReader(new InputStreamReader(
                     process.getInputStream(), StandardCharsets.UTF_8))) {
            send(writer, Map.of("method", "initialize", "id", 0, "params",
                    Map.of("clientInfo", Map.of("name", "hr_automation", "title", "HR Automation",
                            "version", "0.1.0"))));
            response(reader, 0);
            send(writer, Map.of("method", "initialized", "params", Map.of()));
            send(writer, Map.of("method", "account/rateLimits/read", "id", 1));
            JsonNode result = response(reader, 1);

            // 다른 계정의 사용량을 현재 계정에 저장하지 않는다.
            String resultAccountId = result.path("accountId").asText(null);

            if (resultAccountId != null && !resultAccountId.equals(accountId)) {
                throw new IllegalStateException("Codex 사용량 계정 불일치");
            }

            // Codex 기본 버킷을 우선하고 이전 프로토콜의 단일 버킷도 허용한다.
            JsonNode limits = result.path("rateLimitsByLimitId").path("codex");

            if (limits.isMissingNode() || limits.isNull()) {
                limits = result.path("rateLimits");
            }

            if (limits.isMissingNode() || limits.isNull()) {
                throw new IllegalStateException("Codex 사용량 응답 없음");
            }

            return AgentUsageSnapshot.builder()
                    .primaryUsedPercent(percent(limits.path("primary").path("usedPercent")))
                    .primaryResetAt(resetAt(limits.path("primary").path("resetsAt")))
                    .secondaryUsedPercent(percent(limits.path("secondary").path("usedPercent")))
                    .secondaryResetAt(resetAt(limits.path("secondary").path("resetsAt")))
                    .checkedAt(LocalDateTime.now())
                    .build();
        }
    }

    /**
     * JSON-RPC 요청 전송
     */
    private void send(BufferedWriter writer, Map<String, Object> message) throws Exception {
        writer.write(objectMapper.writeValueAsString(message));
        writer.newLine();
        writer.flush();
    }

    /**
     * 요청 ID에 맞는 응답 조회
     */
    private JsonNode response(BufferedReader reader, int requestId) throws Exception {
        String line;

        while ((line = reader.readLine()) != null) {
            JsonNode message = objectMapper.readTree(line);

            if (message.has("method") || message.path("id").asInt(-1) != requestId) {
                continue;
            }

            if (message.has("error")) {
                throw new IllegalStateException("Codex App Server 요청 실패");
            }

            return message.path("result");
        }

        throw new IllegalStateException("Codex App Server 응답 없음");
    }

    /**
     * 사용률 변환
     */
    private BigDecimal percent(JsonNode value) {
        return value.isNumber() ? value.decimalValue().setScale(2, RoundingMode.HALF_UP) : null;
    }

    /**
     * 초기화 일시 변환
     */
    private LocalDateTime resetAt(JsonNode value) {
        return value.isNumber() ? LocalDateTime.ofInstant(Instant.ofEpochSecond(value.asLong()),
                ZoneId.systemDefault()) : null;
    }

    /**
     * Codex 프로세스 구성
     */
    private ProcessBuilder command(Path accountHome, String... arguments) {
        // 실행 파일은 서버 설정에서만 가져오고 계정 홈은 프로세스별로 격리한다.
        String executable = agentAccountProperties.getCodexCommand();

        if (System.getProperty("os.name").toLowerCase().contains("win")
                && !executable.endsWith(".cmd") && !executable.endsWith(".exe")) {
            executable += ".cmd";
        }

        List<String> command = new ArrayList<>();
        command.add(executable);
        command.addAll(List.of(arguments));
        ProcessBuilder processBuilder = new ProcessBuilder(command).redirectErrorStream(true);
        processBuilder.environment().put("CODEX_HOME", accountHome.toString());

        // 부모 프로세스의 다른 계정 인증값이 섞이지 않도록 한다.
        processBuilder.environment().remove("CODEX_ACCESS_TOKEN");
        processBuilder.environment().remove("CODEX_API_KEY");
        processBuilder.environment().remove("OPENAI_API_KEY");
        return processBuilder;
    }

    /**
     * Device Code 출력 수집
     */
    private void readPrompt(Process process, CompletableFuture<AgentDeviceCode> codeFuture) {
        // 인증이 끝날 때까지 콘솔을 소비해 출력 버퍼 정체를 막는다.
        try (BufferedReader reader = process.inputReader()) {
            String verificationUri = null;
            boolean nextCodeLine = false;
            String line;

            while ((line = reader.readLine()) != null) {
                String cleanLine = PatternUtils.ANSI_ESCAPE.matcher(line).replaceAll("").trim();
                Matcher url = PatternUtils.CODEX_DEVICE_URL.matcher(cleanLine);

                if (url.find()) {
                    verificationUri = url.group();
                }

                if (nextCodeLine) {
                    Matcher code = PatternUtils.CODEX_DEVICE_CODE.matcher(cleanLine);

                    if (code.find() && verificationUri != null) {
                        codeFuture.complete(new AgentDeviceCode(verificationUri, code.group(),
                                LocalDateTime.now().plusMinutes(15)));
                        nextCodeLine = false;
                    }
                }

                if (cleanLine.contains("Enter this one-time code")) {
                    nextCodeLine = true;
                }
            }

            codeFuture.completeExceptionally(new IllegalStateException("Codex 인증 코드 출력 없음"));
        } catch (IOException exception) {
            codeFuture.completeExceptionally(exception);
        }
    }

    /**
     * 인증 계정 이메일 추출
     */
    private String email(String idToken) {
        if (idToken == null || idToken.split("\\.").length < 2) {
            return null;
        }

        try {
            String payload = new String(Base64.getUrlDecoder().decode(idToken.split("\\.")[1]));
            return objectMapper.readTree(payload).path("email").asText(null);
        } catch (IOException | IllegalArgumentException exception) {
            return null;
        }
    }
}
