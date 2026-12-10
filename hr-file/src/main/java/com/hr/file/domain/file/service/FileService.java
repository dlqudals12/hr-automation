package com.hr.file.domain.file.service;

import com.hr.core.data.model.entity.file.StoredFile;
import com.hr.file.global.properties.FileProperties;
import com.hr.file.data.repository.file.StoredFileRepository;
import com.hr.file.domain.file.dto.response.FileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    private final StoredFileRepository files;
    private final FileProperties properties;

    /**
     * 이름과 크기를 검증한 뒤 임의 저장 키로 파일과 메타데이터를 함께 등록한다.
     */
    public FileResponse register(MultipartFile upload) throws IOException {
        // 요청 크기 제한을 서비스에서도 확인해 다른 호출 경로의 우회를 막는다.
        if (upload.isEmpty() || upload.getSize() > 20 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "파일 크기 제한");
        }
        String originalName = upload.getOriginalFilename();
        // 원본 이름은 표시용으로만 쓰고 경로 문자는 거절한다.
        if (originalName == null || originalName.isBlank() || originalName.length() > 255
                || originalName.contains("/") || originalName.contains("\\")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "잘못된 파일명");
        }

        Path root = root();
        Files.createDirectories(root);
        String storageKey = UUID.randomUUID().toString();
        Path target = root.resolve(storageKey);
        byte[] data = upload.getBytes();
        try {
            // 신규 파일만 생성하여 이미 있는 저장 키를 덮어쓰지 않는다.
            Files.write(target, data, StandardOpenOption.CREATE_NEW);
            StoredFile metadata = StoredFile.builder()
                    .originalName(originalName)
                    .storageKey(storageKey)
                    .contentType(upload.getContentType())
                    .fileSize(data.length)
                    .checksum(checksum(data))
                    .build();
            StoredFile file = files.save(metadata);
            return FileResponse.from(file);
        } catch (RuntimeException | IOException failure) {
            // DB 저장이 실패하면 고아 파일이 남지 않게 실제 저장 파일을 정리한다.
            Files.deleteIfExists(target);
            throw failure;
        }
    }

    /**
     * 등록자 또는 관리자에게 메타데이터를 반환한다.
     */
    public FileResponse file(Long id, Authentication authentication) {
        return FileResponse.from(authorized(id, authentication));
    }

    /**
     * 동일한 권한 검사 후 다운로드 가능한 파일을 반환한다.
     */
    public ResponseEntity<FileSystemResource> download(Long id, Authentication authentication) {
        StoredFile file = authorized(id, authentication);
        Path target = root().resolve(file.getStorageKey()).normalize();
        // DB 저장 키가 변조되더라도 저장소 루트 밖으로 나갈 수 없다.
        if (!target.startsWith(root()) || !Files.isRegularFile(target)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(file.getOriginalName()).build().toString())
                .contentLength(file.getFileSize()).contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(target));
    }

    /**
     * 소유자와 관리자만 파일을 열 수 있다.
     */
    private StoredFile authorized(Long id, Authentication authentication) {
        StoredFile file = files.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean admin = authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!admin && !authentication.getName().equals(file.getCreatedBy())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return file;
    }

    /**
     * 설정 경로를 정규화해 저장소 루트로 사용한다.
     */
    private Path root() {
        return Path.of(properties.getStorageDir()).toAbsolutePath().normalize();
    }

    /**
     * 파일 내용의 SHA-256 체크섬을 계산한다.
     */
    private String checksum(byte[] data) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
