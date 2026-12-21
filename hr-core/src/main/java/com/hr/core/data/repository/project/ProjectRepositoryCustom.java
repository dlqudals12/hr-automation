package com.hr.core.data.repository.project;

import com.hr.core.data.model.entity.project.Project;
import java.util.List;

/**
 * 프로젝트 관리의 동적 검색 조건을 정의한다.
 */
public interface ProjectRepositoryCustom {

    List<Project> search(Long customerId, String projectName, String projectCode, Long groupId, Long userId, Boolean useYn);

    List<Project> searchInstructionProjects(String keyword);
}
