package com.hr.customer.data.repository.customer;

import com.hr.core.data.model.entity.customer.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * 고객사 코드 중복 확인과 고객사 기본 저장을 담당한다.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByCustomerCode(String customerCode);

    /**
     * 주담당자 배정 경합을 직렬화하기 위해 고객사 행을 잠근다.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Customer c where c.id = :id")
    Optional<Customer> findLocked(@Param("id") Long id);
}
