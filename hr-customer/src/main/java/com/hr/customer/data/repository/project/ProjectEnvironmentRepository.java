package com.hr.customer.data.repository.project;

import com.hr.core.data.model.entity.customer.EnvironmentType;
import com.hr.core.data.model.entity.customer.ProjectEnvironment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 프로젝트별 DEV/PROD 환경의 조회와 중복 확인을 담당한다.
 */
public interface ProjectEnvironmentRepository extends JpaRepository<ProjectEnvironment, Long> {
    List<ProjectEnvironment> findByProjectId(Long projectId);
    boolean existsByProjectIdAndEnvironmentType(Long projectId, EnvironmentType environmentType);
}
