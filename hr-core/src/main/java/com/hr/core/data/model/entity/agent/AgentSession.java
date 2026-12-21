package com.hr.core.data.model.entity.agent;

import com.hr.core.data.model.entity.BaseEntity;
import com.hr.core.data.model.entity.inquiry.InquiryCategory;
import com.hr.core.data.model.entity.project.Project;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

/**
 * 프로젝트 분류 분석 또는 문의 작업 대화를 이어 가는 세션이다.
 */
@Entity
@Table(name = "AGENT_SESSION")
@Comment("AI 대화 세션 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AgentSession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    @Comment("AI 대화 세션 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PROJECT_ID")
    @Comment("대상 프로젝트 ID")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "INQUIRY_CATEGORY_ID")
    @Comment("문의 카테고리 ID")
    private InquiryCategory inquiryCategory;

    @Column(name = "EXTERNAL_SESSION_ID", length = 255)
    @Comment("외부 AI 에이전트 세션 식별자")
    private String externalSessionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "AGENT_TYPE", length = 30)
    @Comment("기본 AI 에이전트 유형")
    private AgentType agentType;

    @Column(name = "TITLE", nullable = false, length = 125)
    @Comment("대화 세션 제목")
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "SESSION_TYPE", nullable = false, length = 30)
    @Comment("대화 세션 유형 PROJECT_CATEGORY_ANALYSIS(카테고리 분석 세션), INQUIRY_WORK(작업 세션)")
    private AgentSessionType sessionType;

    @Column(name = "STATUS", nullable = false, length = 30)
    @Comment("대화 세션 상태")
    private String status;

    @Column(name = "LAST_MESSAGE_AT")
    @Comment("마지막 메시지 등록 일시")
    private LocalDateTime lastMessageAt;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn;

    /**
     * 세션 생성
     */
    @Builder
    public AgentSession(Project project, AgentType agentType, String title,
                        AgentSessionType sessionType) {
        this.project = project;
        this.agentType = agentType;
        this.title = title;
        this.sessionType = sessionType;
        this.status = "ACTIVE";
        this.useYn = true;
    }

    /**
     * 외부 세션 연결
     */
    public void connect(String externalSessionId, LocalDateTime lastMessageAt) {
        this.externalSessionId = externalSessionId;
        this.lastMessageAt = lastMessageAt;
    }

    /**
     * 문의 작업 세션 카테고리 지정
     */
    public void classify(InquiryCategory inquiryCategory) {
        // 최신 문의 분류를 작업 세션에 반영한다.
        this.inquiryCategory = inquiryCategory;
    }

    /**
     * 첫 분석에서 사용할 Agent 유형 지정
     */
    public void assignAgentType(AgentType agentType) {
        this.agentType = agentType;
    }

}
