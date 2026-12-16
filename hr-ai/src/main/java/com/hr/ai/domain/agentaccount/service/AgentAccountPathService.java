package com.hr.ai.domain.agentaccount.service;

import com.hr.ai.global.properties.AgentAccountProperties;
import com.hr.core.global.exception.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;
import java.util.UUID;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * 사용자와 계정별 인증 홈을 서버 관리 경로 아래에 만든다.
 */
@Component
@RequiredArgsConstructor
public class AgentAccountPathService {

    private final AgentAccountProperties agentAccountProperties;

    /**
     * 계정 홈 생성
     */
    public Path create(Long userId) {
        // 외부 입력값을 경로로 사용하지 않고 서버가 계정 폴더 이름을 발급한다.
        Path accountHome = root().resolve("users").resolve(userId.toString())
                .resolve("accounts").resolve(UUID.randomUUID().toString()).normalize();

        // 설정 오류로 저장 루트 밖에 폴더가 만들어지지 않도록 한다.
        if (!accountHome.startsWith(root())) {
            throw new ServiceUnavailableException("Agent 계정 경로 오류");
        }

        try {
            // Codex가 자기 홈에 인증 정보를 기록할 수 있게 폴더를 먼저 만든다.
            Files.createDirectories(accountHome);

            // POSIX 파일 시스템에서는 다른 사용자에게 인증 폴더를 숨긴다.
            if (Files.getFileStore(accountHome).supportsFileAttributeView("posix")) {
                Files.setPosixFilePermissions(accountHome, Set.of(
                        PosixFilePermission.OWNER_READ,
                        PosixFilePermission.OWNER_WRITE,
                        PosixFilePermission.OWNER_EXECUTE));
            }

            return accountHome;
        } catch (IOException exception) {
            throw new ServiceUnavailableException("Agent 계정 폴더 생성 실패");
        }
    }

    /**
     * 저장된 계정 홈 검증
     */
    public Path accountHome(String accountPath) {
        // DB의 저장 경로도 설정된 루트 아래인지 확인한 뒤 파일에 접근한다.
        Path accountHome = Path.of(accountPath).toAbsolutePath().normalize();

        if (!accountHome.startsWith(root()) || accountHome.equals(root())) {
            throw new ServiceUnavailableException("Agent 계정 경로 오류");
        }

        return accountHome;
    }

    /**
     * 계정 홈 삭제
     */
    public void delete(String accountPath) {
        // 계정 홈만 삭제하고 사용자 홈과 저장 루트는 보존한다.
        Path accountHome = accountHome(accountPath);

        if (!Files.exists(accountHome)) {
            return;
        }

        try (Stream<Path> paths = Files.walk(accountHome)) {
            // 자식 파일부터 삭제해야 비어 있지 않은 디렉터리 오류가 나지 않는다.
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        } catch (IOException exception) {
            throw new ServiceUnavailableException("Agent 계정 폴더 삭제 실패");
        }
    }

    /**
     * 저장 루트 조회
     */
    private Path root() {
        return Path.of(agentAccountProperties.getStorageDir()).toAbsolutePath().normalize();
    }
}
