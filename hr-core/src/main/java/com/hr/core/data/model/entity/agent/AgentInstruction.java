package com.hr.core.data.model.entity.agent;

import com.hr.core.data.model.entity.BaseEntity;
import com.hr.core.data.model.entity.project.Project;
import com.hr.core.data.model.entity.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 회사·개인의 전체 및 프로젝트별 Markdown 지침이다.
 */
@Getter
@Entity
@Table(name = "AGENT_INSTRUCTION")
@Comment("회사·개인 공통 및 프로젝트별 AI 지침 관리")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AgentInstruction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    @Comment("AI 지침 ID")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "OWNER_TYPE", length = 30, nullable = false)
    @Comment("지침 소유 유형: COMPANY(회사), PERSONAL(개인)")
    private AgentInstructionOwnerType ownerType;

    @Enumerated(EnumType.STRING)
    @Column(name = "SCOPE_TYPE", length = 30, nullable = false)
    @Comment("지침 적용 범위: GLOBAL(전체), PROJECT(프로젝트)")
    private AgentInstructionScopeType scopeType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID")
    @Comment("개인 지침 소유 사용자 ID, 회사 지침은 NULL")
    private User user;

    @Column(name = "TITLE", length = 125, nullable = false)
    @Comment("지침 제목")
    private String title;

    @Column(name = "CONTENT", columnDefinition = "MEDIUMTEXT", nullable = false)
    @Comment("DB에 저장하는 Markdown 지침 본문")
    private String content;

    @Column(name = "SORT_ORDER", nullable = false)
    @Comment("지침 적용 순서")
    private Integer sortOrder;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn;

    @OneToMany(mappedBy = "agentInstruction", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<AgentInstructionProject> appliedProjects = new ArrayList<>();

    /**
     * 회사 프로젝트 지침 생성
     */
    @Builder
    private AgentInstruction(String title, String content, Boolean useYn) {
        // 등록 경로를 회사 프로젝트 지침으로 고정한다.
        this.ownerType = AgentInstructionOwnerType.COMPANY;
        this.scopeType = AgentInstructionScopeType.PROJECT;
        this.sortOrder = 0;
        this.title = title;
        this.content = content;
        this.useYn = useYn;
    }

    /**
     * 프로젝트 지침 수정
     */
    public void update(String title, String content, Boolean useYn, List<Project> projects) {
        // 편집된 문서와 적용 여부를 함께 반영한다.
        this.title = title;
        this.content = content;
        this.useYn = useYn;
        applyProjects(projects);

        // 프로젝트 연결만 바뀌어도 최종 수정일에 반영한다.
        beforeUpdate();
    }

    /**
     * 적용 프로젝트 변경
     */
    public void applyProjects(List<Project> projects) {
        // 기존 연결을 유지해 중복 키와 등록 감사값 변경을 방지한다.
        Set<Long> selectedProjectIds = projects.stream().map(Project::getId).collect(Collectors.toSet());
        appliedProjects.removeIf(link -> !selectedProjectIds.contains(link.getProject().getId()));
        Set<Long> linkedProjectIds = appliedProjects.stream()
                .map(link -> link.getProject().getId())
                .collect(Collectors.toSet());

        // 새로 선택된 프로젝트만 연결한다.
        for (Project project : projects) {

            if (!linkedProjectIds.contains(project.getId())) {
                appliedProjects.add(AgentInstructionProject.builder()
                        .agentInstruction(this)
                        .project(project)
                        .build());
            }
        }
    }
}
