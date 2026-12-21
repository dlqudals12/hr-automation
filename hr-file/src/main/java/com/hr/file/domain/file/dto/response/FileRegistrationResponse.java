package com.hr.file.domain.file.dto.response;

import com.hr.core.data.model.entity.file.StoredFile;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

/**
 * 업로드가 완료된 파일의 식별자와 표시 정보를 제공한다.
 */
@Getter
@Builder
@Schema(description = "공통 파일 등록 응답")
public class FileRegistrationResponse {

    @Schema(description = "파일 ID")
    private final String fileId;

    @Schema(description = "원본 파일명")
    private final String originalFileName;

    @Schema(description = "파일 크기(바이트)")
    private final Long fileSize;

    /**
     * 파일 등록 응답 변환
     */
    public static FileRegistrationResponse from(StoredFile file) {
        // 내부 저장 경로를 노출하지 않는다.
        return FileRegistrationResponse.builder()
                .fileId(file.getId().toString())
                .originalFileName(file.getOriginalFileName())
                .fileSize(file.getFileSize())
                .build();
    }
}
