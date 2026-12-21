package com.hr.file.domain.file.dto;

import lombok.Builder;
import lombok.Getter;
import org.springframework.core.io.FileSystemResource;

/**
 * 다운로드에 필요한 원본 파일과 응답 정보를 전달한다.
 */
@Getter
@Builder
public class FileDownload {
    private final String originalFileName;
    private final long fileSize;
    private final FileSystemResource resource;
}
