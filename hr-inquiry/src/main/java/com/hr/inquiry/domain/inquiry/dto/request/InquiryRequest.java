package com.hr.inquiry.domain.inquiry.dto.request;

import com.hr.core.data.model.entity.inquiry.SourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class InquiryRequest {

    @NotNull
    private Long customerId;

    private Long projectId;

    private Long assigneeId;

    @NotNull
    private SourceType sourceType;

    private String externalId;

    @NotBlank
    private String title;

    @NotBlank
    private String content;

    public InquiryRequest() { }

    public InquiryRequest(Long customerId, Long projectId, Long assigneeId, SourceType sourceType,
                          String externalId, String title, String content) {
        this.customerId = customerId;
        this.projectId = projectId;
        this.assigneeId = assigneeId;
        this.sourceType = sourceType;
        this.externalId = externalId;
        this.title = title;
        this.content = content;
    }

}
