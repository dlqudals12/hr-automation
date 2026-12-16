package com.hr.customer.domain.project.service;

import com.hr.core.global.exception.BadRequestException;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.exception.DuplicatedException;
import com.hr.core.data.model.entity.customer.Customer;
import com.hr.core.data.model.entity.customer.CustomerManager;
import com.hr.core.data.model.entity.project.Project;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.global.contract.ProjectAssignmentAccess;
import com.hr.core.data.repository.customer.CustomerRepository;
import com.hr.customer.domain.manager.service.CustomerManagerService;
import com.hr.core.data.repository.project.ProjectRepository;
import com.hr.customer.domain.project.dto.request.ProjectRequest;
import com.hr.customer.domain.project.dto.request.ProjectUpdateRequest;
import com.hr.customer.domain.project.dto.response.ProjectResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 프로젝트 관리의 조회와 변경을 한 트랜잭션 경계에서 처리한다.
 */
@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final CustomerRepository customerRepository;
    private final CustomerManagerService customerManagerService;
    private final ProjectAssignmentAccess projectAssignmentAccess;

    /**
     * 프로젝트 목록 조회
     */
    @Transactional(readOnly = true)
    public List<ProjectResponse> projects(Long customerId, String projectName, String projectCode, Long groupId, Long userId, Boolean useYn) {
        // 검색 조건에 맞는 프로젝트만 화면용 필드로 변환한다.
        return projectRepository.search(customerId, projectName, projectCode, groupId, userId, useYn).stream().map(ProjectResponse::from).toList();
    }

    /**
     * 프로젝트 조회
     */
    @Transactional(readOnly = true)
    public ProjectResponse project(Long id) {
        // 없는 프로젝트의 상세 조회는 404로 처리한다.
        Project project = projectRepository.findById(id).orElseThrow(DataNotFoundException::new);

        return ProjectResponse.from(project);
    }

    /**
     * 프로젝트 등록
     */
    @Transactional
    public void register(ProjectRequest request) {
        // 프로젝트의 고객사·대표 담당자·내부 담당자의 관계를 확인한다.
        Customer customer = customerRepository.findById(request.getCustomerId()).filter(Customer::getUseYn)
                .orElseThrow(() -> new BadRequestException("사용 가능한 고객사 없음"));
        CustomerManager manager = request.getCustomerManagerId() == null ? null
                : customerManagerService.validateForCustomer(request.getCustomerManagerId(), customer.getId());
        User user = projectAssignmentAccess.validateProjectAssignee(request.getGroupId(), request.getUserId());

        // 같은 고객사 안에서 프로젝트 코드를 중복 등록하지 않는다.
        validateCode(request.getCustomerId(), request.getProjectCode(), null);

        // 참조 관계를 확인한 프로젝트 정보만 Entity로 조립한다.
        Project project = Project.builder()
                .customer(customer)
                .customerManager(manager)
                .teamGroup(user.getTeamGroup())
                .user(user)
                .projectCode(request.getProjectCode())
                .projectName(request.getProjectName())
                .description(request.getDescription())
                .build();

        // 검증을 마친 새 행을 저장한다.
        projectRepository.save(project);
    }

    /**
     * 프로젝트 수정
     */
    @Transactional
    public void update(Long id, ProjectUpdateRequest request) {
        // 없는 프로젝트는 수정하지 않는다.
        Project project = projectRepository.findById(id).orElseThrow(DataNotFoundException::new);

        // 바뀐 담당 관계와 프로젝트 코드 중복을 저장 전에 검증한다.
        Customer customer = customerRepository.findById(request.getCustomerId()).filter(Customer::getUseYn)
                .orElseThrow(() -> new BadRequestException("사용 가능한 고객사 없음"));
        CustomerManager manager = request.getCustomerManagerId() == null ? null
                : customerManagerService.validateForCustomer(request.getCustomerManagerId(), customer.getId());
        User user = projectAssignmentAccess.validateProjectAssignee(request.getGroupId(), request.getUserId());

        // 기존 프로젝트의 코드는 중복 검사에서 제외한다.
        validateCode(request.getCustomerId(), request.getProjectCode(), project);

        // 검증된 관계와 관리 정보만 변경한다.
        project.update(customer, manager, user.getTeamGroup(), user,
                request.getProjectCode(), request.getProjectName(), request.getDescription());
    }

    /**
     * 프로젝트 사용 여부 변경
     */
    @Transactional
    public void use(Long id, boolean useYn) {
        // 없는 프로젝트의 상태는 변경할 수 없다.
        Project project = projectRepository.findById(id).orElseThrow(DataNotFoundException::new);

        // 물리 삭제 대신 사용 상태를 변경한다.
        project.changeUse(useYn);
    }

    /**
     * 프로젝트 코드 중복 검증
     */
    private void validateCode(Long customerId, String code, Project current) {
        // 코드가 없으면 중복 검사 대상이 없다.
        if (code == null || code.isBlank()) {
            return;
        }

        // 현재 프로젝트의 기존 코드는 중복으로 취급하지 않는다.
        if (current != null && customerId.equals(current.getCustomer().getId()) && code.equals(current.getProjectCode())) {
            return;
        }

        // 같은 고객사가 이미 쓰는 코드는 다시 저장하지 않는다.
        if (projectRepository.existsByCustomer_IdAndProjectCode(customerId, code)) {
            throw new DuplicatedException("중복 프로젝트 코드");
        }
    }

}
