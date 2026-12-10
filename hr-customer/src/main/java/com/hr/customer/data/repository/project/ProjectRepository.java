package com.hr.customer.data.repository.project;

import com.hr.core.data.model.entity.customer.Project;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 고객사 프로젝트의 등록과 PK 기반 조회를 담당한다.
 */
public interface ProjectRepository extends JpaRepository<Project, Long>, ProjectRepositoryCustom { }
