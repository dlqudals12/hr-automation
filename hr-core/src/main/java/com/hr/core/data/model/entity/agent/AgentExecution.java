package com.hr.core.data.model.entity.agent;

import com.hr.core.data.model.entity.BaseEntity;
import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import com.hr.core.data.model.entity.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

/**
 * 한 번의 Agent 분석 실행과 결과 상태를 기록한다.
 */
@Entity
@Table(name = "AGENT_EXECUTION")
@Comment("AI 실행 상태 및 토큰 사용량 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AgentExecution extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    @Comment("AI 실행 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AGENT_SESSION_ID", nullable = false)
    @Comment("AI 대화 세션 ID")
    private AgentSession agentSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AGENT_ACCOUNT_ID", nullable = false)
    @Comment("실행 AI 계정 ID")
    private AgentAccount agentAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "INQUIRY_PROCESSOR_ID")
    @Comment("관련 문의 처리 작업 ID")
    private InquiryProcessor inquiryProcessor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    @Comment("AI 실행 요청 사용자 ID")
    private User user;

    @Column(name = "EXECUTION_TYPE", nullable = false, length = 30)
    @Comment("AI 실행 유형")
    private String executionType;

    @Column(name = "STATUS", nullable = false, length = 30)
    @Comment("AI 실행 상태: REQUESTED(요청 접수), RUNNING(실행 중), COMPLETED(완료), FAILED(실패), CANCELLED(취소)")
    private String status;

    @Column(name = "MODEL", length = 100)
    @Comment("실행 시 사용한 AI 모델")
    private String model;

    @Column(name = "REASONING_EFFORT", length = 30)
    @Comment("실행 시 적용한 추론 수준")
    private String reasoningEffort;

    @Column(name = "INPUT_TOKENS")
    @Comment("입력 토큰 사용량")
    private Long inputTokens;

    @Column(name = "CACHED_INPUT_TOKENS")
    @Comment("캐시된 입력 토큰 사용량")
    private Long cachedInputTokens;

    @Column(name = "OUTPUT_TOKENS")
    @Comment("출력 토큰 사용량")
    private Long outputTokens;

    @Column(name = "EXIT_CODE")
    @Comment("AI 프로세스 종료 코드")
    private Integer exitCode;

    @Column(name = "ERROR_CODE", length = 100)
    @Comment("AI 실행 오류 코드")
    private String errorCode;

    @Column(name = "ERROR_MESSAGE", columnDefinition = "TEXT")
    @Comment("AI 실행 실패 사유")
    private String errorMessage;

    @Column(name = "STARTED_AT")
    @Comment("AI 실행 시작 일시")
    private LocalDateTime startedAt;

    @Column(name = "COMPLETED_AT")
    @Comment("AI 실행 종료 일시")
    private LocalDateTime completedAt;

    @Column(name = "DURATION_SECONDS", insertable = false, updatable = false)
    @Comment("AI 실행 소요 시간(초)")
    private Long durationSeconds;

    /**
     * 분석 실행 생성
     */
    @Builder
    public AgentExecution(AgentSession agentSession, AgentAccount agentAccount,
                          InquiryProcessor inquiryProcessor, User user, String executionType,
                          String model, String reasoningEffort) {
        this.agentSession = agentSession;
        this.agentAccount = agentAccount;
        this.inquiryProcessor = inquiryProcessor;
        this.user = user;
        this.executionType = executionType;
        this.model = model;
        this.reasoningEffort = reasoningEffort;
        this.status = "REQUESTED";
    }

    /**
     * AI 실행 시작
     */
    public void start() {
        // 실제 호출을 시작하는 시각을 요청 접수와 구분한다.
        this.startedAt = LocalDateTime.now();
        this.status = "RUNNING";
    }

    /**
     * 실행 완료
     */
    public void complete(Long inputTokens, Long cachedInputTokens, Long outputTokens) {
        this.inputTokens = inputTokens;
        this.cachedInputTokens = cachedInputTokens;
        this.outputTokens = outputTokens;
        this.status = "COMPLETED";
        this.completedAt = LocalDateTime.now();
    }

    /**
     * 실행 실패
     */
    public void fail(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.status = "FAILED";
        this.completedAt = LocalDateTime.now();
    }

}
