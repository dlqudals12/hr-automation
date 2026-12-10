package com.hr.customer.domain.project.service;

import com.hr.core.data.model.entity.customer.Project;
import com.hr.core.data.model.entity.customer.ProjectEnvironment;
import com.hr.core.global.contract.CustomerAccess;
import com.hr.customer.data.repository.customer.CustomerRepository;
import com.hr.customer.data.repository.project.ProjectEnvironmentRepository;
import com.hr.customer.data.repository.project.ProjectRepository;
import com.hr.customer.domain.project.dto.request.EnvironmentRequest;
import com.hr.customer.domain.project.dto.request.ProjectRequest;
import com.hr.customer.domain.project.dto.request.ProjectUpdate;
import com.hr.customer.domain.project.dto.response.EnvironmentResponse;
import com.hr.customer.domain.project.dto.response.ProjectResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projects;
    private final CustomerRepository customers;
    private final CustomerAccess access;
    private final ProjectEnvironmentRepository environments;

    /**
     * 로그인 회원이 접근할 수 있는 고객사의 프로젝트만 조회한다.
     */
    @Transactional(readOnly = true)
    public List<ProjectResponse> projects(String loginId) {
        var ids = access.customerIds(loginId, "ALL");
        return projects.searchByCustomerIds(ids).stream().map(ProjectResponse::from).toList();
    }

    /**
     * FK가 없는 스키마에서 고객사 존재를 검증하고 프로젝트를 등록한다.
     */
    @Transactional
    public ProjectResponse register(ProjectRequest request) {
        if (!customers.existsById(request.getCustomerId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "고객사 없음");
        }
        Project project = Project.builder()
                .customerId(request.getCustomerId())
                .projectName(request.getProjectName())
                .description(request.getDescription())
                .gitUrl(request.getGitUrl())
                .build();
        return ProjectResponse.from(projects.save(project));
    }

    /**
     * 프로젝트의 소속 고객사는 유지하고 설정만 변경한다.
     */
    @Transactional
    public ProjectResponse update(Long id, ProjectUpdate request) {
        Project project = projects.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        project.update(request.getProjectName(), request.getDescription(), request.getGitUrl(), request.isEnabledYn());
        return ProjectResponse.from(project);
    }

    /**
     * 프로젝트에 등록된 DEV/PROD 환경을 반환한다.
     */
    @Transactional(readOnly = true)
    public List<EnvironmentResponse> environments(Long projectId) {
        if (!projects.existsById(projectId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return environments.findByProjectId(projectId).stream().map(EnvironmentResponse::from).toList();
    }

    /**
     * 프로젝트별 환경 유형의 중복을 막고 환경을 등록한다.
     */
    @Transactional
    public EnvironmentResponse registerEnvironment(Long projectId, EnvironmentRequest request) {
        if (!projects.existsById(projectId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (environments.existsByProjectIdAndEnvironmentType(projectId, request.getEnvironmentType())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "중복 환경");
        }
        // DB UNIQUE 제약도 동시 등록 경합을 막는다.
        ProjectEnvironment environment = ProjectEnvironment.builder()
                .projectId(projectId)
                .environmentType(request.getEnvironmentType())
                .branchName(request.getBranchName())
                .build();
        return EnvironmentResponse.from(environments.save(environment));
    }
}
