package com.hr.customer.data.repository.customer;

import com.hr.core.data.model.entity.customer.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * 고객사 관리의 단건 저장·조회와 동적 검색을 제공한다.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long>, CustomerRepositoryCustom {
    boolean existsByCustomerCode(String customerCode);
}
