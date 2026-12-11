package com.hr.customer.data.repository.manager;

import com.hr.core.data.model.entity.customer.CustomerManager;
import com.hr.core.data.model.entity.customer.QCustomerManager;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 고객사 담당자 관리 목록을 전달받은 조건만 적용하여 검색한다.
 */
@Repository
@RequiredArgsConstructor
public class CustomerManagerRepositoryImpl implements CustomerManagerRepositoryCustom {

    private final JPAQueryFactory jpaQueryFactory;
    private final QCustomerManager customerManager = QCustomerManager.customerManager;

    /**
     * 입력된 검색 조건을 조합한다.
     */
    @Override
    public List<CustomerManager> search(Long customerId, String managerName, String externalPid, Boolean useYn) {
        return jpaQueryFactory
                .selectFrom(customerManager)
                .where(customerIdEq(customerId), managerNameContains(managerName),
                        externalPidContains(externalPid), useYnEq(useYn))
                .orderBy(customerManager.id.desc())
                .fetch();
    }

    /**
     * 고객사가 지정되면 소속 담당자만 조회한다.
     */
    private BooleanExpression customerIdEq(Long customerId) {
        return customerId == null ? null : customerManager.customerId.eq(customerId);
    }

    /**
     * 담당자명이 입력되면 부분 검색한다.
     */
    private BooleanExpression managerNameContains(String managerName) {
        return managerName == null || managerName.isBlank()
                ? null : customerManager.managerName.containsIgnoreCase(managerName);
    }

    /**
     * 외부 식별값이 입력되면 부분 검색한다.
     */
    private BooleanExpression externalPidContains(String externalPid) {
        return externalPid == null || externalPid.isBlank()
                ? null : customerManager.externalPid.containsIgnoreCase(externalPid);
    }

    /**
     * 사용 여부가 지정되면 필터링한다.
     */
    private BooleanExpression useYnEq(Boolean useYn) {
        return useYn == null ? null : customerManager.useYn.eq(useYn);
    }
}
