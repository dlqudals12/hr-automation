package com.hr.core.data.model.entity.agent;

import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.global.util.AuthUtil;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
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
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AgentSessionMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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
    @Builder.Default
    private String role = "ASSISTANT";

    @Column(name = "MESSAGE_TYPE", nullable = false, length = 30)
    @Comment("메시지 유형")
    @Builder.Default
    private String messageType = "ANALYSIS";

    @Column(name = "CONTENT", nullable = false, columnDefinition = "LONGTEXT")
    @Comment("보안 정책이 적용된 메시지 내용")
    private String content;

    @Column(name = "STRUCTURED_DATA", columnDefinition = "LONGTEXT")
    @Comment("보안 정책이 적용된 구조화 응답 데이터")
    private String structuredData;

    @Column(name = "INPUT_TOKENS")
    @Comment("입력 토큰 사용량")
    private Long inputTokens;

    @Column(name = "CACHED_INPUT_TOKENS")
    @Comment("캐시된 입력 토큰 사용량")
    private Long cachedInputTokens;

    @Column(name = "OUTPUT_TOKENS")
    @Comment("출력 토큰 사용량")
    private Long outputTokens;

    @Column(name = "STARTED_AT")
    @Comment("메시지의 AI 실행 시작 일시")
    private LocalDateTime startedAt;

    @Column(name = "COMPLETED_AT")
    @Comment("메시지의 AI 실행 종료 일시")
    private LocalDateTime completedAt;

    @Column(name = "DURATION_SECONDS", insertable = false, updatable = false)
    @Comment("메시지의 AI 실행 소요 시간(초)")
    private Long durationSeconds;

    @Column(name = "CREATED_BY", nullable = false, updatable = false)
    @Comment("등록자 로그인 ID")
    private String createdBy;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    @Comment("등록 일시")
    private LocalDateTime createdAt;

    /**
     * 메시지 실행 시각 기록
     */
    public void recordExecutionTiming() {
        // 메시지에 연결된 실행의 시간 정보를 보존한다.
        startedAt = agentExecution.getStartedAt();
        completedAt = agentExecution.getCompletedAt();
    }

    /**
     * 식별자와 감사값 할당
     */
    @PrePersist
    protected void prepare() {
        // 실행에서 확인한 요청자가 있으면 저장 스레드의 인증 상태와 무관하게 사용한다.
        if (createdBy == null) {
            CustomUserDetails userDetails = AuthUtil.auth();
            createdBy = userDetails == null ? "system" : userDetails.getLoginId();
        }

        createdAt = LocalDateTime.now();
    }
}
