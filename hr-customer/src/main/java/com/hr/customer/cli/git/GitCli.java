package com.hr.customer.cli.git;

import com.hr.core.global.exception.BadRequestException;
import com.hr.core.global.exception.ConflictException;
import com.hr.core.global.exception.ServiceUnavailableException;
import com.hr.customer.cli.git.dto.GitCloneResult;
import com.hr.customer.config.GitProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Git CLI 호출과 로컬 작업 디렉터리 관리
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GitCli {

    private final GitProperties gitProperties;

    /**
     * 저장소명으로 로컬 경로 생성
     */
    public String localPath(String repositoryName) {
        // 단일 폴더명만 허용해 설정한 루트 밖으로 벗어나지 않게 한다.
        if (repositoryName == null || repositoryName.isBlank()) {
            throw new BadRequestException("Git 저장소명이 올바르지 않음");
        }

        String directoryName = repositoryName.trim().toLowerCase(Locale.ROOT);

        if (!directoryName.matches("[\\p{L}\\p{N}_-][\\p{L}\\p{N}._-]*") || directoryName.endsWith(".")) {
            throw new BadRequestException("Git 저장소명은 폴더명으로 사용할 수 없음");
        }

        return root().resolve(directoryName).toString();
    }

    /**
     * 원격 주소 검증
     */
    public void validateRemote(String repositoryUrl) {
        if (repositoryUrl == null
                || repositoryUrl.isBlank()
                || repositoryUrl.startsWith("-")) {
            throw new BadRequestException("Git 저장소 주소가 올바르지 않음");
        }

        if (repositoryUrl.matches("^git@[A-Za-z0-9.-]+:[A-Za-z0-9._/-]+$")) {
            return;
        }

        try {
            URI uri = URI.create(repositoryUrl);
            String scheme = uri.getScheme();

            boolean allowedScheme = "https".equalsIgnoreCase(scheme)
                    || "ssh".equalsIgnoreCase(scheme);

            String userInfo = uri.getUserInfo();

            if (!allowedScheme
                    || uri.getHost() == null
                    || uri.getHost().isBlank()
                    || (userInfo != null && !"git".equals(userInfo))) {
                throw new BadRequestException(
                        "HTTPS 또는 SSH Git 주소만 사용할 수 있음"
                );
            }

        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Git 저장소 주소가 올바르지 않음");
        }
    }

    /**
     * Git 브랜치명 검증
     */
    public void validateBranch(String branch) {
        if (branch == null
                || branch.isBlank()
                || branch.startsWith("-")
                || branch.contains("..")
                || branch.contains("@{")
                || branch.endsWith("/")
                || branch.endsWith(".")
                || !branch.matches("[A-Za-z0-9_./-]+")) {
            throw new BadRequestException("Git 브랜치명이 올바르지 않음");
        }
    }

    /**
     * 일회용 인증값 검증
     */
    public void validateCredential(
            String username,
            String password,
            String repositoryUrl
    ) {
        boolean hasUsername = username != null && !username.isBlank();
        boolean hasPassword = password != null && !password.isBlank();

        if (hasUsername != hasPassword) {
            throw new BadRequestException(
                    "Git 사용자 ID와 비밀번호를 함께 입력하세요"
            );
        }

        if (hasUsername
                && !repositoryUrl.toLowerCase(Locale.ROOT)
                .startsWith("https://")) {
            throw new BadRequestException(
                    "사용자 ID와 비밀번호는 HTTPS Git 저장소에서만 사용할 수 있음"
            );
        }

        if (hasUsername
                && !repositoryUrl.matches("https://[A-Za-z0-9./:_-]+")) {
            throw new BadRequestException(
                    "일회용 인증에 사용할 Git 주소에 지원하지 않는 문자가 있음"
            );
        }
    }

    /**
     * Git 저장소 복제
     */
    public GitCloneResult cloneRepository(
            String repositoryUrl,
            String localPath,
            String branch,
            String username,
            String password
    ) {
        LocalDateTime startedAt = LocalDateTime.now();

        validateRemote(repositoryUrl);
        validateBranch(branch);
        validateCredential(username, password, repositoryUrl);

        // 시작 트랜잭션에서 확정한 경로만 clone 대상으로 사용한다.
        Path target = Path.of(localPath).toAbsolutePath().normalize();

        if (!target.getParent().equals(root())) {
            throw new BadRequestException("Git 저장소 경로가 올바르지 않음");
        }

        Path askPass = null;
        Process process = null;
        Process head = null;

        boolean directoryCreated = false;
        boolean success = false;

        try {
            Files.createDirectories(root());

            // 저장소명을 소문자 폴더명으로 사용
            // 기존 저장소가 존재하거나 복제 중이면 예외 발생
            try {
                Files.createDirectory(target);
                directoryCreated = true;
            } catch (FileAlreadyExistsException exception) {
                throw new ConflictException(
                        "Git 저장소가 이미 존재하거나 복제 작업이 진행 중임"
                );
            }

            boolean hasCredential = username != null
                    && !username.isBlank();

            List<String> arguments = hasCredential
                    ? List.of(
                    gitProperties.getCommand(),
                    "-c", "core.longpaths=true",
                    "-c", "credential.helper=",
                    "clone",
                    "--branch", branch,
                    "--", repositoryUrl,
                    target.toString()
            )
                    : List.of(
                    gitProperties.getCommand(),
                    "-c", "core.longpaths=true",
                    "clone",
                    "--branch", branch,
                    "--", repositoryUrl,
                    target.toString()
            );

            ProcessBuilder command = new ProcessBuilder(arguments);

            command.environment().put("GIT_TERMINAL_PROMPT", "0");
            command.environment().put("GCM_INTERACTIVE", "Never");

            if (hasCredential) {
                askPass = createAskPass();

                command.environment().put(
                        "GIT_ASKPASS", askPass.toString()
                );

                command.environment().put(
                        "HR_GIT_USERNAME", username
                );

                command.environment().put(
                        "HR_GIT_PASSWORD", password
                );
            }

            log.info("========== Git clone 시작 ==========");
            log.info("Repository path: {}", localPath);
            log.info("OS: {}", System.getProperty("os.name"));
            log.info("Git command: {}", gitProperties.getCommand());
            log.info("Branch: {}", branch);
            log.info("Target: {}", target);
            log.info("Credential enabled: {}", hasCredential);

            // Git 실행 결과 및 오류 콘솔 출력
            command.redirectError(ProcessBuilder.Redirect.INHERIT);
            command.redirectOutput(ProcessBuilder.Redirect.INHERIT);

            process = command.start();

            log.info("Git process PID: {}", process.pid());

            if (!process.waitFor(
                    gitProperties.getCloneTimeoutSeconds(),
                    TimeUnit.SECONDS
            )) {
                log.error("Git clone timeout");

                return failed(
                        startedAt,
                        null,
                        "Git clone 제한 시간을 초과함"
                );
            }

            int exitCode = process.exitValue();

            log.info("Git clone exit code: {}", exitCode);

            if (exitCode != 0) {
                return failed(
                        startedAt,
                        exitCode,
                        "Git clone 실행 실패. 서버 로그를 확인하세요"
                );
            }

            // HEAD 커밋 조회
            head = new ProcessBuilder(
                    gitProperties.getCommand(),
                    "-c", "core.longpaths=true",
                    "-C", target.toString(),
                    "rev-parse", "HEAD"
            )
                    .redirectError(ProcessBuilder.Redirect.INHERIT)
                    .start();

            if (!head.waitFor(10, TimeUnit.SECONDS)) {
                return failed(
                        startedAt,
                        null,
                        "Git HEAD 조회 제한 시간을 초과함"
                );
            }

            String hash = new String(
                    head.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8
            ).trim();

            if (head.exitValue() != 0
                    || !hash.matches("(?:[0-9a-fA-F]{40}|[0-9a-fA-F]{64})")) {
                return failed(
                        startedAt,
                        head.exitValue(),
                        "복제한 Git 커밋을 확인할 수 없음"
                );
            }

            GitCloneResult result = GitCloneResult.builder()
                    .success(true)
                    .exitCode(0)
                    .branch(branch)
                    .commitHash(hash)
                    .startedAt(startedAt)
                    .completedAt(LocalDateTime.now())
                    .build();

            success = true;

            log.info(
                    "Git clone 완료. projectId={}, target={}, commitHash={}",
                    localPath,
                    target,
                    hash
            );

            return result;

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            log.error("Git clone 작업 중단", exception);

            return failed(
                    startedAt,
                    null,
                    "Git clone 작업이 중단됨"
            );

        } catch (IOException exception) {
            log.error("Git clone 실행 또는 경로 접근 실패", exception);

            return failed(
                    startedAt,
                    null,
                    "Git clone 실행 또는 로컬 경로 접근 실패"
            );

        } catch (RuntimeException exception) {
            log.error("Git clone 처리 중 예외 발생", exception);
            throw exception;

        } finally {
            destroyProcess(process);
            destroyProcess(head);

            if (askPass != null) {
                try {
                    Files.deleteIfExists(askPass);
                } catch (IOException exception) {
                    log.warn("Git AskPass 파일 삭제 실패", exception);
                }
            }

            // 이번 요청에서 생성한 저장소가 실패한 경우에만 삭제
            if (!success && directoryCreated) {
                deleteDirectory(target);
            }

            log.info("========== Git clone 종료 ==========");
        }
    }

    /**
     * Git 인증 응답 도우미 준비
     */
    private Path createAskPass() throws IOException {
        boolean windows = System.getProperty("os.name")
                .toLowerCase(Locale.ROOT)
                .contains("win");

        Path script = Files.createTempFile(
                "hr-git-askpass-",
                windows ? ".cmd" : ".sh"
        );

        String content = windows
                ? """
                @echo off
                setlocal DisableDelayedExpansion
                set "HR_GIT_PROMPT=%~1"
                powershell.exe -NoProfile -NonInteractive -Command "if ($env:HR_GIT_PROMPT -match 'Username') { [Console]::WriteLine($env:HR_GIT_USERNAME) } elseif ($env:HR_GIT_PROMPT -match 'Password') { [Console]::WriteLine($env:HR_GIT_PASSWORD) } else { exit 1 }"
                """.replace("\n", "\r\n")
                : """
                #!/bin/sh
                case "$1" in
                    *Username*)
                        printf '%s\\n' "$HR_GIT_USERNAME"
                        ;;
                    *Password*)
                        printf '%s\\n' "$HR_GIT_PASSWORD"
                        ;;
                    *)
                        exit 1
                        ;;
                esac
                """;

        try {
            Files.writeString(
                    script,
                    content,
                    StandardCharsets.UTF_8
            );

            if (!windows) {
                Files.setPosixFilePermissions(
                        script,
                        Set.of(
                                PosixFilePermission.OWNER_READ,
                                PosixFilePermission.OWNER_WRITE,
                                PosixFilePermission.OWNER_EXECUTE
                        )
                );
            }

            return script;

        } catch (IOException | RuntimeException exception) {
            try {
                Files.deleteIfExists(script);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw exception;
        }
    }

    /**
     * Git 프로세스 종료
     */
    private void destroyProcess(Process process) {
        if (process == null) {
            return;
        }

        process.descendants()
                .forEach(ProcessHandle::destroyForcibly);

        if (process.isAlive()) {
            process.destroyForcibly();

            try {
                process.waitFor(5, TimeUnit.SECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * 실패한 저장소 디렉터리 삭제
     */
    private void deleteDirectory(Path directory) {
        try {
            if (!Files.exists(directory)) {
                return;
            }

            List<Path> paths;

            try (var stream = Files.walk(directory)) {
                paths = stream
                        .sorted(Comparator.reverseOrder())
                        .toList();
            }

            for (Path path : paths) {
                Files.deleteIfExists(path);
            }

            log.info("Git 저장소 폴더 삭제 완료: {}", directory);

        } catch (IOException exception) {
            log.warn("Git 저장소 폴더 삭제 실패: {}", directory, exception);
        }
    }

    /**
     * 설정파일의 프로젝트 루트 경로 조회
     */
    private Path root() {
        String configured = gitProperties.getProjectRoot();

        if (configured == null || configured.isBlank()) {
            throw new ServiceUnavailableException(
                    "프로젝트 Git 폴더 설정 없음"
            );
        }

        return Path.of(configured)
                .toAbsolutePath()
                .normalize();
    }

    /**
     * Git clone 실패 결과
     */
    private GitCloneResult failed(
            LocalDateTime startedAt,
            Integer exitCode,
            String message
    ) {
        log.error(
                "Git 작업 실패. exitCode={}, message={}",
                exitCode,
                message
        );

        return GitCloneResult.builder()
                .success(false)
                .exitCode(exitCode)
                .errorMessage(message)
                .startedAt(startedAt)
                .completedAt(LocalDateTime.now())
                .build();
    }
}
