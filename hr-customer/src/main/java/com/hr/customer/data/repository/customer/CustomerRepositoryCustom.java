package com.hr.customer.data.repository.customer;

import com.hr.core.data.model.entity.customer.Customer;
import java.util.List;

/**
 * 고객사 관리의 동적 검색 조건을 정의한다.
 */
public interface CustomerRepositoryCustom {

    List<Customer> search(String customerName, String customerCode, Boolean useYn);
}
