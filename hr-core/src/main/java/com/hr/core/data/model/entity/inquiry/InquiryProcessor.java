package com.hr.core.data.model.entity.inquiry;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.model.entity.agent.AgentSession;

import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 분석과 해결 작업을 문의 차수별로 관리한다.
 */
@Entity
@Table(name = "INQUIRY_PROCESSOR")
@Comment("문의 차수별 작업 조건 및 처리 결과 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InquiryProcessor extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    @Comment("문의 처리 작업 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "INQUIRY_ID", nullable = false)
    @Comment("문의 ID")
    private Inquiry inquiry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AGENT_SESSION_ID")
    @Comment("문의 작업 AI 대화 세션 ID")
    private AgentSession agentSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    @Comment("작업 수행 담당자 ID")
    private User user;

    @Column(name = "WORK_NO", nullable = false)
    @Comment("문의 작업 차수")
    private Integer workNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 30)
    @Comment("작업 차수 상태: ANALYZING(분석 중), READY(실행 준비), RUNNING(실행 중), COMPLETED(작업 완료), FAILED(작업 실패)")
    private ProcessorStatus status = ProcessorStatus.ANALYZING;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "CONDITIONS", columnDefinition = "LONGTEXT")
    @Comment("작업 수행 허용 조건 코드 목록. 예: [\"source\",\"verify\"]")
    private List<String> conditions;

    @Column(name = "CONTENT", columnDefinition = "TEXT")
    @Comment("작업 추가 지시사항")
    private String content;

    @Column(name = "RESULT_CONTENT", columnDefinition = "MEDIUMTEXT")
    @Comment("작업 수행 결과")
    private String resultContent;

    @Column(name = "ANALYSIS_FAILURE_REASON", length = 500)
    @Comment("문의 분석 실패 사유")
    private String analysisFailureReason;

    @Column(name = "PUSH_STATUS", length = 30)
    @Comment("Git Push 처리 상태")
    private String pushStatus;

    @Column(name = "STARTED_AT")
    @Comment("작업 시작 일시")
    private LocalDateTime startedAt;

    @Column(name = "COMPLETED_AT")
    @Comment("작업 완료 일시")
    private LocalDateTime completedAt;

    /**
     * 작업 차수 생성
     */
    @Builder
    public InquiryProcessor(Inquiry inquiry, User user, Integer workNo) {
        this.inquiry = inquiry;
        this.user = user;
        this.workNo = workNo;
    }

    /**
     * 문의 작업 AI 세션 연결
     */
    public void connectAgentSession(AgentSession agentSession) {
        // 차수에서 분석과 작업에 사용한 대화를 다시 열 수 있게 한다.
        this.agentSession = agentSession;
    }

    /**
     * 작업 실행 조건 수정
     */
    public void updateExecution(List<String> conditions, String content) {
        this.conditions = new ArrayList<>(conditions);
        this.content = content;
    }

    /**
     * 분석 완료 상태 변경
     */
    public void completeAnalysis() {
        // 분석 보고서는 AI 메시지에 저장하고 차수에는 진행 상태만 남긴다.
        this.status = ProcessorStatus.READY;
    }

    /**
     * 분석 재시작
     */
    public void restartAnalysis() {
        // 같은 차수의 새 시도에는 이전 실패 상태를 남기지 않는다.
        this.analysisFailureReason = null;
        this.completedAt = null;
        this.status = ProcessorStatus.ANALYZING;
    }

    /**
     * 분석 실패 기록
     */
    public void failAnalysis(String reason) {
        // 준비나 AI 호출이 실패한 단계의 사유를 차수에 남긴다.
        this.analysisFailureReason = reason;
        this.status = ProcessorStatus.FAILED;
        this.completedAt = LocalDateTime.now();
    }

    /**
     * 기존 분석을 유지하고 재분석 실패 기록
     */
    public void failReanalysis(String reason) {
        // 기존 보고서와 작업 조건으로 다시 검토할 수 있도록 실행 준비 상태로 되돌린다.
        this.analysisFailureReason = reason;
        this.status = ProcessorStatus.READY;
    }

    /**
     * 작업 시작
     */
    public void start(LocalDateTime startedAt) {
        this.startedAt = startedAt;
        this.status = ProcessorStatus.RUNNING;
    }

    /**
     * 작업 종료
     */
    public void finish(ProcessorStatus status, String resultContent, LocalDateTime completedAt) {
        this.status = status;
        this.resultContent = resultContent;
        this.completedAt = completedAt;
    }

}
