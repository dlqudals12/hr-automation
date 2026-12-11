package com.hr.customer.domain.project.service;

import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.response.ResponseCode;
import com.hr.core.data.model.entity.customer.Customer;
import com.hr.core.data.model.entity.project.Project;
import com.hr.core.global.contract.ProjectAssignmentAccess;
import com.hr.customer.data.repository.customer.CustomerRepository;
import com.hr.customer.data.repository.manager.CustomerManagerRepository;
import com.hr.customer.data.repository.project.ProjectRepository;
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
    private final CustomerManagerRepository customerManagerRepository;
    private final ProjectAssignmentAccess projectAssignmentAccess;

    /**
     * 검색 조건에 맞는 목록을 조회한다.
     */
    @Transactional(readOnly = true)
    public List<ProjectResponse> projects(Long customerId, String projectName, String projectCode, Long groupId, Long userId, Boolean useYn) {
        // 검색 조건에 맞는 프로젝트만 화면용 필드로 변환한다.
        return projectRepository.search(customerId, projectName, projectCode, groupId, userId, useYn).stream().map(ProjectResponse::from).toList();
    }

    /**
     * 식별자로 상세 정보를 조회한다.
     */
    @Transactional(readOnly = true)
    public ProjectResponse project(Long id) {
        // 없는 프로젝트의 상세 조회는 404로 처리한다.
        Project project = projectRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        return ProjectResponse.from(project);
    }

    /**
     * 새 정보를 등록한다.
     */
    @Transactional
    public void register(ProjectRequest request) {
        // 프로젝트의 고객사·대표 담당자·내부 담당자의 관계를 확인한다.
        validateRelations(request.getCustomerId(), request.getCustomerManagerId(), request.getGroupId(), request.getUserId());

        // 같은 고객사 안에서 프로젝트 코드를 중복 등록하지 않는다.
        validateCode(request.getCustomerId(), request.getProjectCode(), null);

        // 참조 관계를 확인한 프로젝트 정보만 Entity로 조립한다.
        Project project = Project.builder()
                .customerId(request.getCustomerId())
                .customerManagerId(request.getCustomerManagerId())
                .groupId(request.getGroupId())
                .userId(request.getUserId())
                .projectCode(request.getProjectCode())
                .projectName(request.getProjectName())
                .description(request.getDescription())
                .build();

        // 검증을 마친 새 행을 저장한다.
        projectRepository.save(project);
    }

    /**
     * 기존 정보를 수정한다.
     */
    @Transactional
    public void update(Long id, ProjectUpdateRequest request) {
        // 없는 프로젝트는 수정하지 않는다.
        Project project = projectRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 바뀐 담당 관계와 프로젝트 코드 중복을 저장 전에 검증한다.
        validateRelations(request.getCustomerId(), request.getCustomerManagerId(), request.getGroupId(), request.getUserId());

        // 기존 프로젝트의 코드는 중복 검사에서 제외한다.
        validateCode(request.getCustomerId(), request.getProjectCode(), project);

        // 검증된 관계와 관리 정보만 변경한다.
        project.update(request.getCustomerId(), request.getCustomerManagerId(), request.getGroupId(), request.getUserId(),
                request.getProjectCode(), request.getProjectName(), request.getDescription());
    }

    /**
     * 사용 여부를 변경한다.
     */
    @Transactional
    public void use(Long id, boolean useYn) {
        // 없는 프로젝트의 상태는 변경할 수 없다.
        Project project = projectRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 물리 삭제 대신 사용 상태를 변경한다.
        project.changeUse(useYn);
    }

    /**
     * 참조 ID가 같은 고객사·내부 그룹에 속하는지 검증한다.
     */
    private void validateRelations(Long customerId, Long managerId, Long groupId, Long userId) {
        // 사용 중지된 고객사에는 프로젝트를 연결하지 않는다.
        if (customerRepository.findById(customerId).filter(Customer::isUseYn).isEmpty()) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "사용 가능한 고객사 없음");
        }

        // 대표 담당자는 입력된 경우에만 고객사 소속을 확인한다.
        if (managerId != null) {
            // 없는 담당자는 프로젝트에 지정할 수 없다.
            var manager = customerManagerRepository.findById(managerId)
                    .orElseThrow(() -> new BusinessException(ResponseCode.BAD_REQUEST, "고객사 담당자 없음"));

            // 다른 고객사의 담당자나 중지된 담당자는 지정하지 않는다.
            if (!manager.isUseYn() || !manager.getCustomerId().equals(customerId)) {
                throw new BusinessException(ResponseCode.BAD_REQUEST, "담당자 고객사 불일치");
            }
        }

        // 내부 담당자는 현재 그룹 소속과 사용 상태를 함께 검증한다.
        projectAssignmentAccess.validateProjectAssignee(groupId, userId);
    }

    /**
     * 고객사 안에서 프로젝트 코드가 중복되지 않게 한다.
     */
    private void validateCode(Long customerId, String code, Project current) {
        // 코드가 없으면 중복 검사 대상이 없다.
        if (code == null || code.isBlank()) {
            return;
        }

        // 현재 프로젝트의 기존 코드는 중복으로 취급하지 않는다.
        if (current != null && customerId.equals(current.getCustomerId()) && code.equals(current.getProjectCode())) {
            return;
        }

        // 같은 고객사가 이미 쓰는 코드는 다시 저장하지 않는다.
        if (projectRepository.existsByCustomerIdAndProjectCode(customerId, code)) {
            throw new BusinessException(ResponseCode.CONFLICT, "중복 프로젝트 코드");
        }
    }

}
