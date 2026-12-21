package com.hr.inquiry.domain.inquiry.dto.response;

import com.hr.core.data.model.entity.file.StoredFile;
import com.hr.core.data.model.entity.inquiry.InquiryAttachment;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

/**
 * 문의 첨부의 목록 표시와 다운로드에 필요한 정보를 제공한다.
 */
@Getter
@Builder
@Schema(description = "문의 첨부파일 조회 응답")
public class InquiryAttachmentResponse {

    @Schema(description = "파일 ID")
    private final String fileId;

    @Schema(description = "원본 파일명")
    private final String originalFileName;

    @Schema(description = "파일 크기(바이트)")
    private final Long fileSize;

    /**
     * 문의 첨부 응답 변환
     */
    public static InquiryAttachmentResponse from(InquiryAttachment attachment) {
        // 다운로드 ID와 원본 표시명만 응답에 포함한다.
        StoredFile file = attachment.getFile();
        return InquiryAttachmentResponse.builder()
                .fileId(file.getId().toString())
                .originalFileName(file.getOriginalFileName())
                .fileSize(file.getFileSize())
                .build();
    }
}
