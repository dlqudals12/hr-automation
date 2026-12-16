package com.hr.inquiry.domain.inquiry.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 문의 정보 탭과 답변 탭에 필요한 기본 정보를 제공한다.
 */
@Getter
@Builder
@Schema(description = "문의 상세 응답")
public class InquiryResponse {
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "문의 ID")
    private final Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "프로젝트 ID")
    private final Long projectId;
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "카테고리 ID")
    private final Long categoryId;
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "내부 담당 사용자 ID")
    private final Long userId;
    @Schema(description = "외부 문의 ID")
    private final String externalCommunityId;
    @Schema(description = "문의 제목")
    private final String title;
    @Schema(description = "문의 내용")
    private final String content;
    @Schema(description = "문의 상태")
    private final InquiryStatus inquiryStatus;
    @Schema(description = "확정 답변")
    private final String replyContent;
    @Schema(description = "접수 일시")
    private final LocalDateTime createdAt;
    @Schema(description = "답변 완료 일시")
    private final LocalDateTime repliedAt;

    /**
     * 문의 응답 변환
     */
    public static InquiryResponse from(Inquiry entity) {
        return InquiryResponse.builder()
                .id(entity.getId())
                .projectId(entity.getProject().getId())
                .categoryId(entity.getInquiryCategory() == null ? null : entity.getInquiryCategory().getId())
                .userId(entity.getUser() == null ? null : entity.getUser().getId())
                .externalCommunityId(entity.getExternalCommunityId())
                .title(entity.getTitle())
                .content(entity.getContent())
                .inquiryStatus(entity.getInquiryStatus())
                .replyContent(entity.getReplyContent())
                .createdAt(entity.getCreatedAt())
                .repliedAt(entity.getRepliedAt())
                .build();
    }
}
