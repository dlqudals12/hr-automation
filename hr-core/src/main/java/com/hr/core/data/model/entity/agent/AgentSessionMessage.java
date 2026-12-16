package com.hr.core.data.model.entity.agent;

import com.hr.core.data.model.entity.IdGenerator;
import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.global.util.AuthUtil;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

/**
 * Agent의 분석 보고서를 새 행으로 누적한다.
 */
@Entity
@Table(name = "AGENT_SESSION_MESSAGE")
@Comment("AI 대화 및 분석 결과 메시지 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AgentSessionMessage {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("AI 대화 메시지 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AGENT_SESSION_ID", nullable = false)
    @Comment("AI 대화 세션 ID")
    private AgentSession agentSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AGENT_EXECUTION_ID")
    @Comment("관련 AI 실행 ID")
    private AgentExecution agentExecution;

    @Column(name = "ROLE", nullable = false, length = 30)
    @Comment("메시지 작성 주체")
    private String role;

    @Column(name = "MESSAGE_TYPE", nullable = false, length = 30)
    @Comment("메시지 유형")
    private String messageType;

    @Column(name = "CONTENT", nullable = false, columnDefinition = "LONGTEXT")
    @Comment("보안 정책이 적용된 메시지 내용")
    private String content;

    @Column(name = "STRUCTURED_DATA", columnDefinition = "LONGTEXT")
    @Comment("보안 정책이 적용된 구조화 응답 데이터")
    private String structuredData;

    @Column(name = "CREATED_BY", nullable = false, updatable = false)
    @Comment("등록자 로그인 ID")
    private String createdBy;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    @Comment("등록 일시")
    private LocalDateTime createdAt;

    /**
     * 분석 메시지 생성
     */
    @Builder
    public AgentSessionMessage(AgentSession agentSession, AgentExecution agentExecution,
                               String content, String structuredData) {
        this.agentSession = agentSession;
        this.agentExecution = agentExecution;
        this.role = "ASSISTANT";
        this.messageType = "ANALYSIS";
        this.content = content;
        this.structuredData = structuredData;
    }

    /**
     * 식별자와 감사값 할당
     */
    @PrePersist
    protected void prepare() {

        if (id == null) {
            id = IdGenerator.next();
        }

        CustomUserDetails userDetails = AuthUtil.auth();
        createdBy = userDetails == null ? "system" : userDetails.getLoginId();
        createdAt = LocalDateTime.now();
    }
}
