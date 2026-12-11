package com.hr.customer.data.repository.project;

import com.hr.core.data.model.entity.project.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * 프로젝트 관리의 단건 저장·조회와 동적 검색을 제공한다.
 */
public interface ProjectRepository extends JpaRepository<Project, Long>, ProjectRepositoryCustom {
    boolean existsByCustomerIdAndProjectCode(Long customerId, String projectCode);
}
