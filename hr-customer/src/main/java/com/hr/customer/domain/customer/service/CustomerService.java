package com.hr.customer.domain.customer.service;

import com.hr.core.data.model.entity.customer.Customer;
import com.hr.core.global.contract.CustomerAccess;
import com.hr.customer.data.repository.customer.CustomerRepository;
import com.hr.customer.domain.customer.dto.request.CustomerRequest;
import com.hr.customer.domain.customer.dto.request.CustomerUpdate;
import com.hr.customer.domain.customer.dto.response.CustomerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customers;
    private final CustomerAccess access;

    /**
     * 서버에서 계산한 담당 범위에 포함된 고객사만 조회한다.
     */
    @Transactional(readOnly = true)
    public List<CustomerResponse> customers(String loginId) {
        // 입력 고객사 목록은 받지 않고, 로그인 회원의 그룹/주담당 배정으로 범위를 계산한다.
        var ids = access.customerIds(loginId, "ALL");
        return customers.findAllById(ids).stream().map(CustomerResponse::from).toList();
    }

    /**
     * 고객사 코드를 중복 검사하고 신규 고객사를 등록한다.
     */
    @Transactional
    public CustomerResponse register(CustomerRequest request) {
        if (customers.existsByCustomerCode(request.getCustomerCode())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "중복 고객사 코드");
        }
        // DB UNIQUE 제약도 경합 상황의 마지막 중복을 막는다.
        Customer customer = Customer.builder()
                .externalId(request.getExternalId())
                .customerCode(request.getCustomerCode())
                .customerName(request.getCustomerName())
                .description(request.getDescription())
                .build();
        return CustomerResponse.from(customers.save(customer));
    }

    /**
     * 고객사 코드의 불변성을 유지하며 사용 여부를 변경한다.
     */
    @Transactional
    public CustomerResponse update(Long id, CustomerUpdate request) {
        Customer customer = customers.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        customer.update(request.getExternalId(), request.getCustomerName(), request.getDescription(), request.isEnabledYn());
        return CustomerResponse.from(customer);
    }
}
