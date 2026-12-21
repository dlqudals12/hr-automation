package com.hr.core.data.model.entity.file;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

/**
 * 서버 디렉터리에 저장한 원본 파일의 메타데이터다.
 */
@Getter
@Entity
@Table(name = "`FILE`")
@Comment("공통 파일 메타데이터 관리")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StoredFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    @Comment("파일 ID")
    private Long id;

    @Column(name = "ORIGINAL_FILE_NAME", length = 255, nullable = false)
    @Comment("원본 파일명")
    private String originalFileName;

    @Column(name = "STORAGE_PATH", length = 500, nullable = false)
    @Comment("파일 저장 루트 기준 상대 경로")
    private String storagePath;

    @Column(name = "CONTENT_TYPE", length = 255, nullable = false)
    @Comment("파일 MIME 타입")
    private String contentType;

    @Column(name = "FILE_SIZE", nullable = false)
    @Comment("파일 크기(바이트)")
    private Long fileSize;

    @Column(name = "CREATED_BY", length = 255, nullable = false, updatable = false)
    @Comment("등록자 로그인 ID")
    private String createdBy;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    @Comment("등록 일시")
    private LocalDateTime createdAt;

    /**
     * 파일 메타데이터 생성
     */
    @Builder
    private StoredFile(String originalFileName, String storagePath, String contentType, Long fileSize,
                       String createdBy, LocalDateTime createdAt) {
        this.originalFileName = originalFileName;
        this.storagePath = storagePath;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }
}
