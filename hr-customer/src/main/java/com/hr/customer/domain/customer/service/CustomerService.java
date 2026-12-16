package com.hr.customer.domain.customer.service;

import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.exception.DuplicatedException;
import com.hr.core.data.model.entity.customer.Customer;
import com.hr.core.data.repository.customer.CustomerRepository;
import com.hr.customer.domain.customer.dto.request.CustomerRequest;
import com.hr.customer.domain.customer.dto.request.CustomerUpdateRequest;
import com.hr.customer.domain.customer.dto.response.CustomerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 고객사 관리의 조회와 변경을 한 트랜잭션 경계에서 처리한다.
 */
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    /**
     * 고객사 목록 조회
     */
    @Transactional(readOnly = true)
    public List<CustomerResponse> customers(String customerName, String customerCode, Boolean useYn) {
        // 입력된 조건으로 고객사를 검색하고 화면용 필드만 반환한다.
        return customerRepository.search(customerName, customerCode, useYn)
                .stream().map(CustomerResponse::from).toList();
    }

    /**
     * 고객사 조회
     */
    @Transactional(readOnly = true)
    public CustomerResponse customer(Long id) {
        // 없는 고객사는 상세 조회에 포함하지 않는다.
        Customer customer = customerRepository.findById(id)
                .orElseThrow(DataNotFoundException::new);

        return CustomerResponse.from(customer);
    }

    /**
     * 고객사 등록
     */
    @Transactional
    public void register(CustomerRequest request) {
        // 고객사 코드는 값이 있을 때만 중복을 검사한다.
        validateCode(request.getCustomerCode(), null);

        Customer customer = Customer.builder()
                .customerCode(request.getCustomerCode())
                .customerName(request.getCustomerName())
                .description(request.getDescription())
                .build();

        // 검증을 마친 새 행을 저장한다.
        customerRepository.save(customer);
    }

    /**
     * 고객사 수정
     */
    @Transactional
    public void update(Long id, CustomerUpdateRequest request) {
        // 없는 고객사의 수정 요청은 거부한다.
        Customer customer = customerRepository.findById(id)
                .orElseThrow(DataNotFoundException::new);

        // 변경하려는 고객사 코드가 다른 행과 충돌하는지 확인한다.
        validateCode(request.getCustomerCode(), customer);

        // 고객사의 식별자는 유지하고 관리 정보만 갱신한다.
        customer.update(request.getCustomerCode(), request.getCustomerName(), request.getDescription());
    }

    /**
     * 고객사 사용 여부 변경
     */
    @Transactional
    public void updateUse(Long id, boolean useYn) {
        // 없는 고객사의 사용 상태는 변경할 수 없다.
        Customer customer = customerRepository.findById(id)
                .orElseThrow(DataNotFoundException::new);

        // 물리 삭제 대신 사용 상태를 변경한다.
        customer.changeUse(useYn);
    }


    /**
     * 고객사 코드 중복 검증
     */
    private void validateCode(String code, Customer current) {
        // 코드가 입력되지 않으면 중복을 검사할 대상이 없다.
        if (code == null || code.isBlank()) {
            return;
        }

        // 같은 고객사의 기존 코드는 중복으로 취급하지 않는다.
        if (current != null && code.equals(current.getCustomerCode())) {
            return;
        }

        // 다른 고객사가 이미 쓰는 코드는 등록하지 않는다.
        if (customerRepository.existsByCustomerCode(code)) {
            throw new DuplicatedException("중복 고객사 코드");
        }
    }

}
