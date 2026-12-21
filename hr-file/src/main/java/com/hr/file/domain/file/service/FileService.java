package com.hr.file.domain.file.service;

import com.hr.core.data.model.entity.file.StoredFile;
import com.hr.core.data.repository.file.StoredFileRepository;
import com.hr.core.global.contract.FileDownloadAccess;
import com.hr.core.global.contract.FileStorage;
import com.hr.core.global.exception.BadRequestException;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.exception.ServiceUnavailableException;
import com.hr.file.config.FileStorageProperties;
import com.hr.file.domain.file.dto.FileDownload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 원본 파일과 DB 메타데이터를 함께 등록하고 접근 가능한 파일을 제공한다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FileService implements FileStorage {

    private static final DateTimeFormatter STORAGE_DIRECTORY_FORMAT = DateTimeFormatter.ofPattern("uuuu/MM");

    private final FileStorageProperties fileStorageProperties;
    private final StoredFileRepository storedFileRepository;
    private final List<FileDownloadAccess> fileDownloadAccesses;

    /**
     * 공통 파일 저장
     */
    @Override
    @Transactional
    public StoredFile store(String originalFileName, String contentType, InputStream content, String loginId) {
        try (InputStream source = content) {
            // 브라우저가 전달한 경로와 제어 문자는 다운로드 파일명에서 제외한다.
            String name = fileName(originalFileName);
            LocalDateTime now = LocalDateTime.now();
            String storagePath = now.format(STORAGE_DIRECTORY_FORMAT) + "/"
                    + UUID.randomUUID().toString().replace("-", "");

            // 디렉터리를 필요할 때만 만들고 저장 루트 아래에 원본을 기록한다.
            Path root = Files.createDirectories(storageRoot()).toRealPath();
            Path target = root.resolve(storagePath);
            Path directory = Files.createDirectories(target.getParent()).toRealPath();

            if (!directory.startsWith(root)) {
                throw new ServiceUnavailableException("파일 저장 경로를 사용할 수 없습니다.");
            }

            // 저장 중 실패하거나 DB가 롤백되면 이 요청에서 생성한 원본을 지운다.
            Path destination = directory.resolve(target.getFileName());
            long fileSize;
            try (OutputStream output = Files.newOutputStream(destination, StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE)) {
                registerRollbackCleanup(destination);
                fileSize = source.transferTo(output);
            }

            // 실제로 디스크에 쓴 용량과 상대 경로만 DB에 기록한다.
            return storedFileRepository.save(StoredFile.builder()
                    .originalFileName(name)
                    .storagePath(storagePath)
                    .contentType(contentType == null || contentType.isBlank() || contentType.length() > 255
                            ? MediaType.APPLICATION_OCTET_STREAM_VALUE : contentType)
                    .fileSize(fileSize)
                    .createdBy(loginId)
                    .createdAt(now)
                    .build());
        } catch (IOException exception) {
            // 물리 경로와 구현 오류는 응답에 노출하지 않는다.
            log.error("원본 파일 저장 실패", exception);
            throw new ServiceUnavailableException("파일을 저장할 수 없습니다.");
        }
    }

    /**
     * 파일 다운로드 조회
     */
    @Transactional(readOnly = true)
    public FileDownload download(Long id, String loginId) {
        // 독립 등록한 파일은 업로더만, 업무 첨부는 업무 접근 권한으로 조회한다.
        StoredFile file = storedFileRepository.findById(id).orElseThrow(DataNotFoundException::new);
        boolean ownsStandaloneFile = loginId.equals(file.getCreatedBy())
                && fileDownloadAccesses.stream().noneMatch(access -> access.isAttached(id));

        if (!ownsStandaloneFile
                && fileDownloadAccesses.stream().noneMatch(access -> access.canDownload(id, loginId))) {
            throw new DataNotFoundException();
        }

        // Resource를 반환해 응답 본문을 파일에서 스트리밍한다.
        return FileDownload.builder()
                .originalFileName(file.getOriginalFileName())
                .fileSize(file.getFileSize())
                .resource(new FileSystemResource(originalPath(file)))
                .build();
    }

    /**
     * 저장된 원본 경로 조회
     */
    @Override
    public Path originalPath(StoredFile file) {
        // 저장 디렉터리 밖으로 이어지는 경로는 제공하지 않는다.
        try {
            Path root = storageRoot().toRealPath();
            Path original = root.resolve(file.getStoragePath()).toRealPath();

            if (!original.startsWith(root) || !Files.isRegularFile(original)) {
                throw new DataNotFoundException("파일 원본을 찾을 수 없습니다.");
            }

            return original;
        } catch (IOException exception) {
            throw new DataNotFoundException("파일 원본을 찾을 수 없습니다.");
        }
    }

    /**
     * 파일 저장 루트 조회
     */
    private Path storageRoot() {
        return fileStorageProperties.storageDir().toAbsolutePath().normalize();
    }

    /**
     * 원본 파일명 정리
     */
    private String fileName(String originalFileName) {
        // 브라우저에서 보낸 Windows 경로도 마지막 파일명만 사용한다.
        String name = originalFileName == null ? "" : originalFileName.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).replaceAll("\\p{Cntrl}", "").strip();

        // 비어 있거나 다운로드에 사용할 수 없는 파일명은 등록하지 않는다.
        if (name.isBlank() || name.length() > 255 || name.equals(".") || name.equals("..")) {
            throw new BadRequestException("올바르지 않은 파일명입니다.");
        }

        return name;
    }

    /**
     * 원본 파일 롤백 정리 등록
     */
    private void registerRollbackCleanup(Path destination) {
        // 외부 업무 트랜잭션까지 종료된 뒤 원본의 유지 여부를 결정한다.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {

                if (status != STATUS_ROLLED_BACK) {
                    return;
                }

                try {
                    Files.deleteIfExists(destination);
                } catch (IOException exception) {
                    log.error("롤백된 원본 파일 정리 실패", exception);
                }
            }
        });
    }
}
