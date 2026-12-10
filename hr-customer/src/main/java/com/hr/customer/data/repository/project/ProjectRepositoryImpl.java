package com.hr.customer.data.repository.project;

import com.hr.core.data.model.entity.customer.Project;
import com.hr.core.data.model.entity.customer.QProject;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Set;

/**
 * QueryDSL로 고객사 접근 범위를 DB 조회 조건에 적용한다.
 */
public class ProjectRepositoryImpl implements ProjectRepositoryCustom {

    private final JPAQueryFactory queries;
    public ProjectRepositoryImpl(EntityManager entityManager) {
        this.queries = new JPAQueryFactory(entityManager);
    }

    /**
     * 허용 고객사만 조회해 다른 고객사 프로젝트가 메모리로 로딩되지 않게 한다.
     */
    @Override
    public List<Project> searchByCustomerIds(Set<Long> customerIds) {
        if (customerIds.isEmpty()) {
            return List.of();
        }
        QProject project = QProject.project;
        return queries.selectFrom(project).where(project.customerId.in(customerIds))
                .orderBy(project.projectName.asc()).fetch();
    }
}
