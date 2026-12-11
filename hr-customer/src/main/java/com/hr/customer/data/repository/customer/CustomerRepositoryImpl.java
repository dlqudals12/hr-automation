package com.hr.customer.data.repository.customer;

import com.hr.core.data.model.entity.customer.Customer;
import com.hr.core.data.model.entity.customer.QCustomer;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 고객사 관리 목록을 전달받은 조건만 적용하여 검색한다.
 */
@Repository
@RequiredArgsConstructor
public class CustomerRepositoryImpl implements CustomerRepositoryCustom {

    private final JPAQueryFactory jpaQueryFactory;
    private final QCustomer customer = QCustomer.customer;

    /**
     * 입력된 검색 조건을 조합한다.
     */
    @Override
    public List<Customer> search(String customerName, String customerCode, Boolean useYn) {
        return jpaQueryFactory
                .selectFrom(customer)
                .where(customerNameContains(customerName), customerCodeContains(customerCode), useYnEq(useYn))
                .orderBy(customer.id.desc())
                .fetch();
    }

    /**
     * 고객사명이 입력되면 부분 검색한다.
     */
    private BooleanExpression customerNameContains(String customerName) {
        return customerName == null || customerName.isBlank()
                ? null : customer.customerName.containsIgnoreCase(customerName);
    }

    /**
     * 고객사 코드가 입력되면 부분 검색한다.
     */
    private BooleanExpression customerCodeContains(String customerCode) {
        return customerCode == null || customerCode.isBlank()
                ? null : customer.customerCode.containsIgnoreCase(customerCode);
    }

    /**
     * 사용 여부가 지정되면 필터링한다.
     */
    private BooleanExpression useYnEq(Boolean useYn) {
        return useYn == null ? null : customer.useYn.eq(useYn);
    }
}
