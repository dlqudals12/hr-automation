package com.hr.customer.data.repository.project;

import com.hr.core.data.model.entity.customer.Project;

import java.util.List;
import java.util.Set;

/**
 * 권한으로 허용된 고객사 ID 목록에 속한 프로젝트만 검색하는 계약이다.
 */
public interface ProjectRepositoryCustom {
    List<Project> searchByCustomerIds(Set<Long> customerIds);
}
