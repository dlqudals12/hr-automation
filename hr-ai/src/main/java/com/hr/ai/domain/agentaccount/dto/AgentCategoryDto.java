package com.hr.ai.domain.agentaccount.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@Builder
public class AgentCategoryDto {

    private Long id;
    private String categoryCode;
    private String categoryName;
    private String description;
    private Integer level;
    private Long parentInquiryCategoryId;
    
}
