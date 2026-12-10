package com.hr.file.domain.file.dto.response;

import com.hr.core.data.model.entity.file.StoredFile;
import lombok.Builder;
import lombok.Getter;

@Getter
public class FileResponse {

    private final String id;
    private final String originalName;
    private final String contentType;
    private final long fileSize;
    private final String checksum;

    @Builder
    public FileResponse(String id, String originalName, String contentType, long fileSize, String checksum) {
        this.id = id;
        this.originalName = originalName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.checksum = checksum;
    }

    /**
     * StoredFile의 공개 응답 필드만 변환하고 식별자는 문자열로 유지한다.
     */
    public static FileResponse from(StoredFile file) {
        return FileResponse.builder()
                .id(file.getId().toString())
                .originalName(file.getOriginalName())
                .contentType(file.getContentType())
                .fileSize(file.getFileSize())
                .checksum(file.getChecksum())
                .build();
    }
}
