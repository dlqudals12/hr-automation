package com.hr.ai.domain.agentinstruction.service;

import com.hr.ai.domain.agentinstruction.dto.request.AgentInstructionRequest;
import com.hr.ai.domain.agentinstruction.dto.request.AgentInstructionUpdateRequest;
import com.hr.ai.domain.agentinstruction.dto.response.AgentInstructionProjectResponse;
import com.hr.ai.domain.agentinstruction.dto.response.AgentInstructionResponse;
import com.hr.core.data.model.entity.agent.AgentInstruction;
import com.hr.core.data.model.entity.project.Project;
import com.hr.core.data.repository.agent.AgentInstructionRepository;
import com.hr.core.data.repository.project.ProjectRepository;
import com.hr.core.global.exception.DataNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.auditing.AuditingHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.hr.core.data.model.entity.agent.AgentInstructionOwnerType.COMPANY;
import static com.hr.core.data.model.entity.agent.AgentInstructionScopeType.GLOBAL;
import static com.hr.core.data.model.entity.agent.AgentInstructionScopeType.PROJECT;

/**
 * 회사 공통 지침과 회사 프로젝트 지침을 관리한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AgentInstructionService {

    private final AgentInstructionRepository agentInstructionRepository;
    private final ProjectRepository projectRepository;
    private final AuditingHandler jpaAuditingHandler;

    /**
     * 회사 공통 지침 조회
     */
    public AgentInstructionResponse globalInstruction() {
        // 첫 저장 전에도 단일 편집 화면을 제공한다.
        return agentInstructionRepository.findByOwnerTypeAndScopeType(COMPANY, GLOBAL)
                .map(instruction -> AgentInstructionResponse.from(instruction, true))
                .orElseGet(() -> AgentInstructionResponse.builder()
                        .title("공통 지침")
                        .content("")
                        .useYn(true)
                        .projects(List.of())
                        .build());
    }

    /**
     * 문의 분석용 회사 지침 조회
     */
    public String analysisInstructions(Long projectId) {
        // 회사 공통 지침을 먼저 적용하고 문의 프로젝트에 연결된 지침을 이어 붙인다.
        return agentInstructionRepository.findAnalysisInstructions(COMPANY, GLOBAL, PROJECT, projectId).stream()
                .filter(instruction -> !instruction.getContent().isBlank())
                .map(instruction -> (instruction.getScopeType() == GLOBAL
                        ? "### 회사 공통 지침" : "### 공통 프로젝트 지침 · " + instruction.getTitle())
                        + "\n\n" + instruction.getContent())
                .collect(Collectors.joining("\n\n"));
    }

    /**
     * 회사 공통 지침 저장
     */
    @Transactional
    public void writeGlobal(String content, String loginId) {
        // 첫 저장이 동시에 들어와도 DB 단일 건 제약을 사용한다.
        agentInstructionRepository.writeCompanyGlobal(content, loginId);
    }

    /**
     * 공통 프로젝트 지침 목록 조회
     */
    public List<AgentInstructionResponse> instructions() {
        // 목록은 지침과 적용 프로젝트만 표시한다.
        return agentInstructionRepository.findAllByOwnerTypeAndScopeTypeOrderBySortOrderAscIdDesc(COMPANY, PROJECT)
                .stream()
                .map(instruction -> AgentInstructionResponse.from(instruction, false))
                .toList();
    }

    /**
     * 공통 프로젝트 지침 상세 조회
     */
    public AgentInstructionResponse instruction(Long id) {
        // 회사 프로젝트 지침만 상세 화면에서 열 수 있다.
        AgentInstruction instruction = agentInstructionRepository.findByIdAndOwnerTypeAndScopeType(id, COMPANY, PROJECT)
                .orElseThrow(DataNotFoundException::new);
        return AgentInstructionResponse.from(instruction, true);
    }

    /**
     * 적용 프로젝트 검색
     */
    public List<AgentInstructionProjectResponse> projects(String keyword) {
        // 고객사명과 프로젝트명에 해당하는 후보를 제공한다.
        return projectRepository.searchInstructionProjects(keyword).stream()
                .map(AgentInstructionProjectResponse::from)
                .toList();
    }

    /**
     * 공통 프로젝트 지침 등록
     */
    @Transactional
    public void register(AgentInstructionRequest request) {
        // 현재 존재하는 프로젝트만 적용할 수 있다.
        List<Project> projects = validateProjects(request.getProjectIds());

        // 본문과 프로젝트 연결을 함께 등록한다.
        AgentInstruction instruction = AgentInstruction.builder()
                .title(request.getTitle().trim())
                .content(request.getContent())
                .useYn(request.getUseYn())
                .build();
        instruction.applyProjects(projects);
        agentInstructionRepository.save(instruction);
    }

    /**
     * 공통 프로젝트 지침 수정
     */
    @Transactional
    public void update(AgentInstructionUpdateRequest request) {
        // 동일한 지침의 프로젝트 연결 변경을 순서대로 처리한다.
        AgentInstruction instruction = agentInstructionRepository
                .findLockedByIdAndOwnerTypeAndScopeType(request.getId(), COMPANY, PROJECT)
                .orElseThrow(DataNotFoundException::new);
        List<Project> projects = validateProjects(request.getProjectIds());

        // 문서와 적용 범위를 한 트랜잭션에서 바꾼다.
        instruction.update(request.getTitle().trim(), request.getContent(), request.getUseYn(), projects);

        // 연결 테이블만 변경된 경우에도 지침 본문의 수정 감사값을 갱신한다.
        jpaAuditingHandler.markModified(instruction);
    }

    /**
     * 공통 프로젝트 지침 삭제
     */
    @Transactional
    public void delete(Long id) {
        // 회사 공통·개인 지침은 이 삭제 경로에서 제외한다.
        AgentInstruction instruction = agentInstructionRepository.findLockedByIdAndOwnerTypeAndScopeType(id, COMPANY, PROJECT)
                .orElseThrow(DataNotFoundException::new);

        // 매핑과 지침을 함께 삭제한다.
        agentInstructionRepository.delete(instruction);
    }

    /**
     * 적용 프로젝트 검증
     */
    private List<Project> validateProjects(List<Long> projectIds) {
        // 같은 프로젝트를 반복 전달해도 연결은 한 건이다.
        Set<Long> uniqueProjectIds = new LinkedHashSet<>(projectIds);
        List<Project> projects = projectRepository.findAllById(uniqueProjectIds);

        // 존재하지 않는 프로젝트가 하나라도 있으면 저장을 중단한다.
        if (projects.size() != uniqueProjectIds.size()) {
            throw new DataNotFoundException("적용 프로젝트를 찾을 수 없습니다.");
        }

        return projects;
    }
}
