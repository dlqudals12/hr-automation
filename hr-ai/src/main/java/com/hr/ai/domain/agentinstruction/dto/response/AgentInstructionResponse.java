package com.hr.ai.domain.agentinstruction.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import com.hr.core.data.model.entity.agent.AgentInstruction;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@Schema(description = "회사 지침 조회 결과")
public class AgentInstructionResponse {

    @Schema(description = "지침 ID")
    private final String id;

    @Schema(description = "지침명")
    private final String title;

    @Schema(description = "Markdown 본문")
    private final String content;

    @Schema(description = "사용 여부")
    private final Boolean useYn;

    @Schema(description = "최종 수정일")
    private final LocalDateTime updatedAt;

    @Schema(description = "적용 프로젝트 목록")
    private final List<AgentInstructionProjectResponse> projects;

    /**
     * 회사 지침 응답 변환
     */
    public static AgentInstructionResponse from(AgentInstruction instruction, boolean includeContent) {
        // 편집 화면에서만 Markdown 본문을 전송한다.
        return AgentInstructionResponse.builder()
                .id(instruction.getId().toString())
                .title(instruction.getTitle())
                .content(includeContent ? instruction.getContent() : null)
                .useYn(instruction.getUseYn())
                .updatedAt(instruction.getUpdatedAt() == null ? instruction.getCreatedAt() : instruction.getUpdatedAt())
                .projects(instruction.getAppliedProjects().stream()
                        .map(link -> AgentInstructionProjectResponse.from(link.getProject()))
                        .toList())
                .build();
    }
}
