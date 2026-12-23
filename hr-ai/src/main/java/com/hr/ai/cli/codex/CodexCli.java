package com.hr.ai.cli.codex;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.ai.domain.agentaccount.dto.AgentAuthSnapshot;
import com.hr.ai.domain.agentaccount.dto.AgentDeviceCode;
import com.hr.ai.domain.agentaccount.dto.AgentUsageSnapshot;
import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.dto.response.CategoryAnalysisResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryReanalysisResponse;
import com.hr.ai.global.properties.AgentAccountProperties;
import com.hr.core.global.exception.ConflictException;
import com.hr.core.global.exception.ServiceUnavailableException;
import com.hr.core.global.util.PatternUtils;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.regex.Matcher;

/**
 * Codex 인증과 사용량 조회 및 구조화 분석을 처리한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CodexCli {

    private final AgentAccountProperties agentAccountProperties;

    private final ObjectMapper objectMapper;

    @Qualifier("codexTimeoutScheduler")
    private final ScheduledExecutorService codexTimeoutScheduler;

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
            Thread.ofVirtual().name("codex-account-login-output")
                    .start(() -> readPrompt(process, codeFuture));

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

            if (accessToken == null || accessToken.isBlank()
                    || refreshToken == null || refreshToken.isBlank()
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
    public AgentResponse<InquiryAnalysisResponse> analyze(
            String accessToken, Long inquiryId, String sessionId,
            String workDirectory, String prompt, String schema) {

        return analyze(accessToken, "inquiry", inquiryId, sessionId,
                workDirectory, prompt, schema, InquiryAnalysisResponse.class, ignored -> {
                });
    }

    /**
     * 문의 재분석 요청
     */
    public AgentResponse<InquiryReanalysisResponse> reanalyze(
            String accessToken, Long inquiryId, String sessionId,
            String workDirectory, String prompt, String schema) {

        // 재분석에는 기존 세션의 대화가 필요하다.
        if (sessionId == null || sessionId.isBlank()) {
            throw new ServiceUnavailableException("재분석할 Codex 세션 ID 없음");
        }

        // 기존 문의 세션에서 보고서 변경 항목을 별도 응답 형식으로 받는다.
        return analyze(accessToken, "inquiry", inquiryId, sessionId,
                workDirectory, prompt, schema, InquiryReanalysisResponse.class, ignored -> {
                });
    }

    /**
     * 문의 작업 세션 대화 실행
     */
    public AgentResponse<String> chat(String accessToken, Long inquiryId, String sessionId,
                                      String workDirectory, String prompt, Consumer<String> onSessionOpened) {
        // 분석과 동일한 세션 홈에서 최종 텍스트 답변을 받는다.
        return analyze(accessToken, "inquiry", inquiryId, sessionId, workDirectory, prompt, null, String.class, onSessionOpened);
    }

    /**
     * 카테고리 판정 요청
     */
    public AgentResponse<CategoryAnalysisResponse> analyzeCategory(
            String accessToken, Long projectId, String sessionId,
            String workDirectory, String prompt, String schema) {

        return analyze(accessToken, "category", projectId, sessionId,
                workDirectory, prompt, schema, CategoryAnalysisResponse.class, ignored -> {
                });
    }

    /**
     * 구조화 분석 요청
     */
    private <T> AgentResponse<T> analyze(
            String accessToken, String sessionScope, Long scopeId, String sessionId,
            String workDirectory, String prompt, String schema, Class<T> responseType, Consumer<String> onSessionOpened) {

        // 실제 인증 토큰 없이는 모델 요청을 시작하지 않는다.
        if (accessToken == null || accessToken.isBlank()) {
            throw new ServiceUnavailableException("Codex 인증 토큰 없음");
        }

        Process process = null;

        try {
            // 공통 세션 저장 위치를 사용해 계정 토큰 교체 후에도 차수를 이어 간다.
            Path sharedHome = Path.of(agentAccountProperties.getStorageDir(), "analysis")
                    .toAbsolutePath().normalize();
            Path sessionHome = sharedHome;
            Path rollout = null;

            // 파일이 있는 홈을 사용하고, Codex에 해당 파일을 직접 지정한다.
            if (sessionId != null && !sessionId.isBlank()) {
                rollout = sessionRollout(sharedHome, sessionId);

                if (rollout == null) {
                    Path previousHome = sharedHome.resolve(sessionScope).resolve(scopeId.toString());
                    rollout = sessionRollout(previousHome, sessionId);

                    if (rollout != null) {
                        sessionHome = previousHome;
                    }
                }
            }

            Files.createDirectories(sessionHome);

            ProcessBuilder processBuilder = analysisCommand(sessionHome);

            // 분석 대상 Git 저장소를 프로세스의 작업 디렉터리로 지정한다.
            Path directory = Path.of(workDirectory).toAbsolutePath().normalize();
            processBuilder.directory(directory.toFile());

            // 표준 출력의 JSON-RPC 형식을 유지하면서 표준 오류는 콘솔에 출력한다.
            processBuilder.redirectErrorStream(false);
            processBuilder.redirectError(ProcessBuilder.Redirect.INHERIT);

            log.info("Codex 분석 시작. scope={}, scopeId={}, sessionId={}, workDirectory={}",
                    sessionScope, scopeId, sessionId, directory);

            log.info("Codex 실행 명령: {}", processBuilder.command());

            process = processBuilder.start();

            // 인증값과 문의 내용은 명령줄에 남지 않도록 표준 입출력으로 전달한다.
            Process startedProcess = process;
            Path savedRollout = rollout;

            log.info("Codex Home: {}", sessionHome.toAbsolutePath());

            // AI 작업 스레드에서 직접 응답을 읽고, 시한이 지나면 예약 실행기가 프로세스를 종료한다.
            AgentResponse<T> result = exchangeWithDeadline(startedProcess,
                    agentAccountProperties.getAnalysisTimeoutSeconds(), () -> exchangeAnalysis(
                            startedProcess,
                            accessToken,
                            sessionId,
                            savedRollout,
                            directory.toString(),
                            prompt,
                            schema,
                            responseType, onSessionOpened));

            log.info("Codex 분석 완료. scopeId={}, sessionId={}",
                    scopeId, result.getSessionId());

            return result;

        } catch (InterruptedException exception) {
            // 스레드 중단 상태를 복원해 상위 실행 흐름에서도 중단을 감지할 수 있도록 한다.
            Thread.currentThread().interrupt();

            log.warn("Codex 분석 중단. scopeId={}, sessionId={}",
                    scopeId, sessionId, exception);

            throw new ServiceUnavailableException("Codex 문의 분석 중단");
        } catch (TimeoutException exception) {
            // 설정된 분석 제한 시간 내에 응답을 받지 못한 경우를 구분한다.
            log.error("Codex 분석 시간 초과. scopeId={}, sessionId={}, timeout={}초",
                    scopeId, sessionId,
                    agentAccountProperties.getAnalysisTimeoutSeconds(), exception);

            throw new ServiceUnavailableException("Codex 문의 분석 시간 초과");
        } catch (IOException exception) {
            // 디렉터리 생성과 프로세스 실행 및 입출력 오류를 처리한다.
            log.error("Codex 프로세스 입출력 실패. scopeId={}, sessionId={}",
                    scopeId, sessionId, exception);

            throw new ServiceUnavailableException("Codex 프로세스 입출력 실패");
        } catch (ServiceUnavailableException exception) {
            // 기존 서비스 예외를 다시 감싸지 않고 원래 실패 메시지를 유지한다.
            log.error("Codex 분석 실패. scopeId={}, sessionId={}",
                    scopeId, sessionId, exception);

            throw exception;
        } catch (Exception exception) {
            // 명시적으로 처리하지 않은 예외도 Stack Trace를 기록한다.
            log.error("Codex 분석 중 예상하지 못한 오류 발생. scopeId={}, sessionId={}",
                    scopeId, sessionId, exception);

            throw new ServiceUnavailableException("Codex 문의 분석 실패");
        } finally {
            if (process != null) {
                closeAnalysisProcess(process);
            }
        }
    }

    /**
     * Codex 동기 입출력 시한 적용
     */
    private <T> T exchangeWithDeadline(Process process, long timeoutSeconds, Callable<T> exchange) throws Exception {
        // 정상 종료와 타임아웃 중 먼저 확정된 쪽만 종료 상태를 기록한다.
        AtomicBoolean finished = new AtomicBoolean();

        ScheduledFuture<?> deadline = codexTimeoutScheduler.schedule(() -> {

            if (finished.compareAndSet(false, true)) {
                destroyProcessTree(process);
            }
        }, timeoutSeconds, TimeUnit.SECONDS);

        T result;

        try {
            result = exchange.call();
        } catch (Exception exception) {

            if (finished.compareAndSet(false, true)) {
                throw exception;
            }

            // 프로세스 강제 종료로 파이프가 닫혔으면 입출력 오류 대신 타임아웃으로 분류한다.
            TimeoutException timeout = new TimeoutException("Codex 분석 시한 초과");
            timeout.initCause(exception);
            throw timeout;
        } finally {
            deadline.cancel(false);
        }

        if (!finished.compareAndSet(false, true)) {
            throw new TimeoutException("Codex 분석 시한 초과");
        }

        return result;
    }

    /**
     * Codex 분석 프로세스 정리
     */
    private void closeAnalysisProcess(Process process) {
        try {
            // 정상 응답 뒤에는 표준 입력을 닫아 프로세스가 스스로 종료하게 한다.
            process.getOutputStream().close();

            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                destroyProcessTree(process);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            destroyProcessTree(process);
        } catch (IOException exception) {
            destroyProcessTree(process);
            log.warn("Codex 프로세스 종료 실패", exception);
        }
    }

    /**
     * Codex 프로세스 트리 강제 종료
     */
    private void destroyProcessTree(Process process) {
        // 하위 프로세스가 상속한 파이프도 함께 닫히도록 트리 전체를 종료한다.
        try {
            process.descendants().forEach(ProcessHandle::destroyForcibly);
        } finally {
            process.destroyForcibly();
        }
    }

    /**
     * Codex 세션 파일 조회
     */
    private Path sessionRollout(Path home, String sessionId) throws IOException {
        // 활성 세션을 먼저 찾고, 이전에 보관된 세션도 확인한다.
        for (String directory : List.of("sessions", "archived_sessions")) {
            Path sessionDirectory = home.resolve(directory);

            if (!Files.isDirectory(sessionDirectory)) {
                continue;
            }

            try (var files = Files.find(sessionDirectory, 4, (path, attributes) ->
                    attributes.isRegularFile() && path.getFileName().toString().startsWith("rollout-")
                            && path.getFileName().toString().endsWith("-" + sessionId + ".jsonl"))) {
                Path rollout = files.findFirst().orElse(null);

                if (rollout != null) {
                    return rollout;
                }
            }
        }

        return null;
    }

    /**
     * 분석용 Codex 명령 구성
     */
    private ProcessBuilder analysisCommand(Path sessionHome) {
        // 기본 ChatGPT 인증 경로를 사용하고 공통 인증 파일에는 토큰을 저장하지 않는다.
        List<String> arguments = new ArrayList<>(List.of(
                "app-server",
                "-c", "model_provider=\"openai\"",
                "-c", "cli_auth_credentials_store=\"ephemeral\"",
                "-c", "approval_policy=\"never\"",
                "-c", "sandbox_mode=\"read-only\"",
                "-c", "history.persistence=\"save-all\""
        ));

        // Windows에서만 네이티브 샌드박스 옵션을 전달한다.
        if (isWindows()) {
            arguments.addAll(List.of("-c", "windows.sandbox=\"elevated\""));
        }

        // App Server와 표준 입출력으로 통신한다.
        arguments.add("--stdio");
        return command(sessionHome, arguments.toArray(String[]::new));
    }

    /**
     * App Server 분석 요청 교환
     */
    private <T> AgentResponse<T> exchangeAnalysis(
            Process process, String accessToken, String previousSessionId,
            Path rollout, String workDirectory, String prompt, String schema,
            Class<T> responseType, Consumer<String> onSessionOpened) throws Exception {

        // 연결마다 initialize와 initialized를 먼저 전달한다.
        try (BufferedWriter writer = process.outputWriter(StandardCharsets.UTF_8);
             BufferedReader reader = process.inputReader(StandardCharsets.UTF_8)) {

            send(writer, Map.of(
                    "method", "initialize",
                    "id", 0,
                    "params", Map.of(
                            "clientInfo", Map.of(
                                    "name", "hr_automation",
                                    "title", "HR Automation",
                                    "version", "0.1.0"
                            ),
                            "capabilities", Map.of(
                                    "experimentalApi", true
                            )
                    )
            ));

            analysisResponse(reader, writer, 0);

            send(writer, Map.of(
                    "method", "initialized",
                    "params", Map.of()
            ));

            // 전달받은 Access Token을 현재 App Server 프로세스에만 적용한다.
            applyAccessToken(reader, writer, accessToken);

            // 지정된 세션이 있으면 기존 Codex 대화를 이어 간다.
            String sessionId = openThread(
                    reader, writer, previousSessionId, rollout, workDirectory);
            onSessionOpened.accept(sessionId);

            // 대화는 텍스트 응답을, 분석은 지정된 JSON 스키마를 요청한다.
            Map<String, Object> turn = new LinkedHashMap<>();
            turn.put("threadId", sessionId);
            turn.put("input", List.of(Map.of("type", "text", "text", prompt, "textElements", List.of())));

            if (schema != null) {
                turn.put("outputSchema", objectMapper.readTree(schema));
            }

            send(writer, Map.of(
                    "method", "turn/start",
                    "id", 3,
                    "params", turn
            ));

            // 분석 시작 응답과 완료 이벤트를 동일한 연결에서 수집한다.
            return readAnalysis(reader, writer, sessionId, responseType);
        }
    }

    /**
     * 분석 프로세스 인증 토큰 적용
     */
    private void applyAccessToken(
            BufferedReader reader, BufferedWriter writer,
            String accessToken) throws Exception {

        // Access Token의 Payload에서 계정 식별 정보를 추출한다.
        String[] parts = accessToken.split("\\.");

        if (parts.length != 3) {
            throw new IOException("Codex Access Token 형식 오류");
        }

        JsonNode claims;

        try {
            claims = objectMapper.readTree(
                    Base64.getUrlDecoder().decode(parts[1]));

        } catch (IllegalArgumentException exception) {
            throw new IOException("Codex Access Token 정보 조회 실패");
        }

        JsonNode auth = claims.path("https://api.openai.com/auth");

        String accountId = auth.path("chatgpt_account_id").asText(null);
        String planType = auth.path("chatgpt_plan_type").asText(null);

        if (accountId == null || accountId.isBlank()) {
            throw new IOException("Codex 인증 계정 식별자 없음");
        }

        // 기존 토큰을 직접 전달하고 Device Code 인증은 다시 수행하지 않는다.
        Map<String, Object> params = new HashMap<>();

        params.put("type", "chatgptAuthTokens");
        params.put("accessToken", accessToken);
        params.put("chatgptAccountId", accountId);

        if (planType != null && !planType.isBlank()) {
            params.put("chatgptPlanType", planType);
        }

        send(writer, Map.of(
                "method", "account/login/start",
                "id", 1,
                "params", params
        ));

        analysisResponse(reader, writer, 1);
    }

    /**
     * 분석 세션 생성 및 재사용
     */
    private String openThread(
            BufferedReader reader, BufferedWriter writer,
            String previousSessionId, Path rollout, String workDirectory) throws Exception {

        // 분석 대상 저장소와 읽기 전용 실행 정책을 세션에 적용한다.
        Map<String, Object> params = new HashMap<>();

        params.put("cwd", workDirectory);
        params.put("approvalPolicy", "never");
        params.put("sandbox", "read-only");

        boolean resume = previousSessionId != null
                && !previousSessionId.isBlank();

        if (resume) {
            params.put("threadId", previousSessionId);

            // 디스크에 있는 세션은 App Server의 ID 검색에 의존하지 않는다.
            if (rollout != null) {
                params.put("path", rollout.toString());
            }
        } else {
            params.put("ephemeral", false);
        }

        send(writer, Map.of(
                "method", resume ? "thread/resume" : "thread/start",
                "id", 2,
                "params", params
        ));

        JsonNode result = analysisResponse(reader, writer, 2);

        String sessionId = result.path("thread")
                .path("id").asText(null);

        if (sessionId == null || sessionId.isBlank()) {
            throw new IOException("Codex 분석 세션 정보 없음");
        }

        // 경로로 재개하더라도 다른 세션에 분석을 이어 쓰지 않는다.
        if (resume && !previousSessionId.equals(sessionId)) {
            throw new IOException("Codex에서 재개한 세션 ID가 요청한 ID와 다름");
        }

        return sessionId;
    }

    /**
     * 분석 JSON-RPC 결과 수집
     */
    private <T> AgentResponse<T> readAnalysis(
            BufferedReader reader, BufferedWriter writer,
            String sessionId, Class<T> responseType) throws Exception {

        String answer = null;
        String turnId = null;

        Long inputTokens = null;
        Long cachedInputTokens = null;
        Long outputTokens = null;
        AgentUsageSnapshot accountUsage = null;

        String line;

        while ((line = reader.readLine()) != null) {
            JsonNode event = objectMapper.readTree(line);

            // 분석 시작 요청의 응답에서 현재 실행 턴을 확인한다.
            if (!event.has("method") && event.path("id").asInt(-1) == 3) {
                if (event.hasNonNull("error")) {
                    throw new IOException("Codex 분석 시작 요청 실패. code="
                            + event.path("error").path("code").asText());
                }

                turnId = event.path("result").path("turn")
                        .path("id").asText(null);

                continue;
            }

            // 서버의 추가 인증 갱신이나 승인 요청은 현재 분석에서 처리하지 않는다.
            if (event.has("method") && event.has("id")) {
                rejectServerRequest(writer, event);
            }

            String method = event.path("method").asText();
            JsonNode params = event.path("params");

            // 다른 세션과 실행 턴의 이벤트는 현재 분석 결과에 포함하지 않는다.
            String eventThreadId = params.path("threadId").asText(null);
            String eventTurnId = params.path("turnId").asText(null);

            if (eventThreadId != null && !sessionId.equals(eventThreadId)) {
                continue;
            }

            if (turnId != null && eventTurnId != null
                    && !turnId.equals(eventTurnId)) {
                continue;
            }

            switch (method) {
                case "turn/started" -> {
                    if (turnId == null) {
                        turnId = params.path("turn").path("id").asText(null);
                    }
                }

                case "item/completed" -> {
                    // 완료된 모델 응답만 최종 분석 결과 후보로 사용한다.
                    JsonNode item = params.path("item");

                    if ("agentMessage".equals(item.path("type").asText())) {
                        answer = item.path("text").asText(null);
                    }
                }

                case "thread/tokenUsage/updated" -> {
                    // 현재 실행에서 전달된 최근 토큰 사용량을 수집한다.
                    JsonNode usage = params.path("tokenUsage").path("last");

                    inputTokens = usage.path("inputTokens").isNumber()
                            ? usage.path("inputTokens").asLong() : null;

                    cachedInputTokens = usage.path("cachedInputTokens").isNumber()
                            ? usage.path("cachedInputTokens").asLong() : null;

                    outputTokens = usage.path("outputTokens").isNumber()
                            ? usage.path("outputTokens").asLong() : null;
                }

                case "account/rateLimits/updated" -> {
                    // 실제 분석에 사용한 계정의 Codex 한도만 기록한다.
                    JsonNode limits = params.path("rateLimits");

                    if ("codex".equals(limits.path("limitId").asText("codex"))
                            && (limits.path("primary").path("usedPercent").isNumber()
                            || limits.path("secondary").path("usedPercent").isNumber())) {
                        accountUsage = usageSnapshot(limits);
                    }
                }

                case "turn/completed" -> {
                    // App Server는 연결을 유지하므로 턴 완료를 분석 종료 기준으로 사용한다.
                    JsonNode turn = params.path("turn");

                    if (turnId != null && !turnId.equals(turn.path("id").asText())) {
                        continue;
                    }

                    if (!"completed".equals(turn.path("status").asText())) {
                        throw new IOException("Codex 분석 턴 실패. status="
                                + turn.path("status").asText());
                    }

                    if (answer == null || answer.isBlank()) {
                        throw new IOException("Codex 분석 응답 누락");
                    }

                    T data = responseType == String.class ? responseType.cast(answer)
                            : objectMapper.readValue(answer, responseType);

                    return AgentResponse.<T>builder()
                            .sessionId(sessionId)
                            .data(data)
                            .inputTokens(inputTokens)
                            .cachedInputTokens(cachedInputTokens)
                            .outputTokens(outputTokens)
                            .accountUsage(accountUsage)
                            .build();
                }

                case "error" -> {
                    // 재시도가 예정된 오류는 최종 분석 실패로 처리하지 않는다.
                    boolean willRetry = params.path("willRetry").asBoolean(false);

                    log.warn("Codex 분석 오류 이벤트. sessionId={}, willRetry={}",
                            sessionId, willRetry);

                    if (!willRetry) {
                        throw new IOException("Codex 분석 오류 발생");
                    }
                }

                default -> {
                    // 분석 결과와 관계없는 진행 이벤트는 소비만 한다.
                }
            }
        }

        throw new IOException("Codex 분석 응답 누락");
    }

    /**
     * 분석 요청 ID에 맞는 응답 조회
     */
    private JsonNode analysisResponse(
            BufferedReader reader, BufferedWriter writer,
            int requestId) throws Exception {

        String line;

        while ((line = reader.readLine()) != null) {
            JsonNode message = objectMapper.readTree(line);

            // 응답 대기 중에도 서버에서 전달한 추가 요청을 확인한다.
            if (message.has("method") && message.has("id")) {
                rejectServerRequest(writer, message);
            }

            if (message.has("method") || message.path("id").asInt(-1) != requestId) {
                continue;
            }

            if (message.hasNonNull("error")) {
                JsonNode error = message.path("error");

                throw new IOException(
                        "Codex App Server 요청 실패. requestId=" + requestId
                                + ", code=" + error.path("code").asInt()
                                + ", message=" + error.path("message").asText()
                                + ", data=" + error.path("data")
                );
            }

            return message.path("result");
        }

        throw new IOException("Codex App Server 응답 없음");
    }

    /**
     * 분석 중 추가 서버 요청 거부
     */
    private void rejectServerRequest(
            BufferedWriter writer, JsonNode request) throws Exception {

        // 자동 분석에서는 인증 갱신과 사용자 승인이 필요한 작업을 수행하지 않는다.
        String method = request.path("method").asText();

        send(writer, Map.of(
                "id", request.get("id"),
                "error", Map.of(
                        "code", -32000,
                        "message", "Unsupported server request"
                )
        ));

        throw new IOException("Codex 추가 서버 요청 발생. method=" + method);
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
                    Map.of("clientInfo", Map.of("name", "hr_automation",
                            "title", "HR Automation", "version", "0.1.0"))));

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

            return usageSnapshot(limits);
        }
    }

    /**
     * Codex 계정 사용량 변환
     */
    private AgentUsageSnapshot usageSnapshot(JsonNode limits) {
        // 한도 사용률과 초기화 시각은 같은 수신 결과에서 읽는다.
        return AgentUsageSnapshot.builder()
                .primaryUsedPercent(usagePercent(limits.path("primary").path("usedPercent")))
                .primaryResetAt(resetAt(limits.path("primary").path("resetsAt")))
                .secondaryUsedPercent(usagePercent(limits.path("secondary").path("usedPercent")))
                .secondaryResetAt(resetAt(limits.path("secondary").path("resetsAt")))
                .checkedAt(LocalDateTime.now())
                .build();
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
    private BigDecimal usagePercent(JsonNode value) {
        return value.isNumber()
                ? BigDecimal.valueOf(100)
                .subtract(value.decimalValue())
                .setScale(2, RoundingMode.HALF_UP) : null;
    }

    /**
     * 초기화 일시 변환
     */
    private LocalDateTime resetAt(JsonNode value) {
        return value.isNumber()
                ? LocalDateTime.ofInstant(
                Instant.ofEpochSecond(value.asLong()),
                ZoneId.systemDefault()) : null;
    }

    /**
     * Codex 프로세스 구성
     */
    private ProcessBuilder command(Path accountHome, String... arguments) {
        // 실행 파일은 서버 설정에서만 가져오고 계정 홈은 프로세스별로 격리한다.
        String executable = agentAccountProperties.getCodexCommand();

        // Windows에서 확장자가 없는 실행 파일은 npm의 명령 스크립트로 연다.
        if (isWindows()
                && !executable.endsWith(".cmd") && !executable.endsWith(".exe")) {
            executable += ".cmd";
        }

        List<String> command = new ArrayList<>();

        command.add(executable);
        command.addAll(List.of(arguments));

        ProcessBuilder processBuilder = new ProcessBuilder(command)
                .redirectErrorStream(true);

        processBuilder.environment().put("CODEX_HOME", accountHome.toString());

        // 부모 프로세스의 다른 계정 인증값이 섞이지 않도록 한다.
        processBuilder.environment().remove("CODEX_ACCESS_TOKEN");
        processBuilder.environment().remove("CODEX_API_KEY");
        processBuilder.environment().remove("OPENAI_API_KEY");

        return processBuilder;
    }

    /**
     * Windows 실행 환경 확인
     */
    private boolean isWindows() {
        // JVM이 실행 중인 OS를 기준으로 플랫폼 옵션을 선택한다.
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");
    }

    /**
     * Device Code 출력 수집
     */
    private void readPrompt(
            Process process, CompletableFuture<AgentDeviceCode> codeFuture) {

        // 인증이 끝날 때까지 콘솔을 소비해 출력 버퍼 정체를 막는다.
        try (BufferedReader reader = process.inputReader()) {
            String verificationUri = null;
            boolean nextCodeLine = false;
            String line;

            while ((line = reader.readLine()) != null) {
                String cleanLine = PatternUtils.ANSI_ESCAPE.matcher(line)
                        .replaceAll("").trim();

                Matcher url = PatternUtils.CODEX_DEVICE_URL.matcher(cleanLine);

                if (url.find()) {
                    verificationUri = url.group();
                }

                if (nextCodeLine) {
                    Matcher code = PatternUtils.CODEX_DEVICE_CODE.matcher(cleanLine);

                    if (code.find() && verificationUri != null) {
                        codeFuture.complete(new AgentDeviceCode(
                                verificationUri,
                                code.group(),
                                LocalDateTime.now().plusMinutes(15)));

                        nextCodeLine = false;
                    }
                }

                if (cleanLine.contains("Enter this one-time code")) {
                    nextCodeLine = true;
                }
            }

            codeFuture.completeExceptionally(
                    new IllegalStateException("Codex 인증 코드 출력 없음"));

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
            String payload = new String(
                    Base64.getUrlDecoder().decode(idToken.split("\\.")[1]));

            return objectMapper.readTree(payload).path("email").asText(null);

        } catch (IOException | IllegalArgumentException exception) {
            return null;
        }
    }
}
