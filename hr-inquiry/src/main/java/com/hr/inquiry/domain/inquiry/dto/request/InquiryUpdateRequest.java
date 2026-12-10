package com.hr.inquiry.domain.inquiry.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class InquiryUpdateRequest {

    private Long projectId;

    private Long assigneeId;

    @NotBlank
    private String title;

    @NotBlank
    private String content;

}
