package com.hr.core.data.repository.manager;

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
     * 고객사 담당자 목록 검색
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
     * 고객사 ID 조건
     */
    private BooleanExpression customerIdEq(Long customerId) {
        return customerId == null ? null : customerManager.customer.id.eq(customerId);
    }

    /**
     * 담당자명 포함 조건
     */
    private BooleanExpression managerNameContains(String managerName) {
        return managerName == null || managerName.isBlank()
                ? null : customerManager.managerName.containsIgnoreCase(managerName);
    }

    /**
     * 외부 담당자 ID 포함 조건
     */
    private BooleanExpression externalPidContains(String externalPid) {
        return externalPid == null || externalPid.isBlank()
                ? null : customerManager.externalPid.containsIgnoreCase(externalPid);
    }

    /**
     * 사용 여부 조건
     */
    private BooleanExpression useYnEq(Boolean useYn) {
        return useYn == null ? null : customerManager.useYn.eq(useYn);
    }
}
