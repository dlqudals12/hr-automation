package com.hr.core.data.model.entity.agent;

import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.data.model.entity.project.Project;
import com.hr.core.global.util.AuthUtil;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

/**
 * 프로젝트 지침과 적용 프로젝트의 연결을 관리한다.
 */
@Getter
@Entity
@Table(name = "AGENT_INSTRUCTION_PROJECT")
@Comment("프로젝트별 공통·개인 AI 지침 적용 관계")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AgentInstructionProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    @Comment("AI 지침 프로젝트 적용 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "AGENT_INSTRUCTION_ID", nullable = false)
    @Comment("AI 지침 ID")
    private AgentInstruction agentInstruction;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PROJECT_ID", nullable = false)
    @Comment("적용 프로젝트 ID")
    private Project project;

    @Column(name = "CREATED_BY", nullable = false, updatable = false)
    @Comment("등록자 로그인 ID")
    private String createdBy;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    @Comment("등록 일시")
    private LocalDateTime createdAt;

    /**
     * 프로젝트 지침 연결 생성
     */
    @Builder
    private AgentInstructionProject(AgentInstruction agentInstruction, Project project) {
        this.agentInstruction = agentInstruction;
        this.project = project;
    }

    /**
     * 연결 등록 감사값 설정
     */
    @PrePersist
    private void beforeInsert() {
        // 선택을 저장한 담당자를 기록한다.
        CustomUserDetails userDetails = AuthUtil.auth();
        createdBy = userDetails == null ? "system" : userDetails.getLoginId();
        createdAt = LocalDateTime.now();
    }
}
