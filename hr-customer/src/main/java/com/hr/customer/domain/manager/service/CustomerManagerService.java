package com.hr.customer.domain.manager.service;

import com.hr.core.global.exception.BadRequestException;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.exception.DuplicatedException;
import com.hr.core.data.model.entity.customer.Customer;
import com.hr.core.data.model.entity.customer.CustomerManager;
import com.hr.core.data.repository.manager.CustomerManagerRepository;
import com.hr.core.data.repository.customer.CustomerRepository;
import com.hr.customer.domain.manager.dto.request.CustomerManagerRequest;
import com.hr.customer.domain.manager.dto.request.CustomerManagerUpdateRequest;
import com.hr.customer.domain.manager.dto.response.CustomerManagerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 고객사 담당자 관리의 조회와 변경을 한 트랜잭션 경계에서 처리한다.
 */
@Service
@RequiredArgsConstructor
public class CustomerManagerService {

    private final CustomerManagerRepository customerManagerRepository;
    private final CustomerRepository customerRepository;

    /**
     * 고객사 담당자 목록 조회
     */
    @Transactional(readOnly = true)
    public List<CustomerManagerResponse> managers(Long customerId, String managerName, String externalPid, Boolean useYn) {
        // 입력된 조건으로 담당자를 검색하고 화면용 필드만 반환한다.
        return customerManagerRepository.search(customerId, managerName, externalPid, useYn)
                .stream().map(CustomerManagerResponse::from).toList();
    }

    /**
     * 고객사 담당자 조회
     */
    @Transactional(readOnly = true)
    public CustomerManagerResponse manager(Long id) {
        // 없는 담당자의 상세 조회는 404로 처리한다.
        CustomerManager customerManager = customerManagerRepository.findById(id)
                .orElseThrow(DataNotFoundException::new);

        return CustomerManagerResponse.from(customerManager);
    }

    /**
     * 고객사 담당자 등록
     */
    @Transactional
    public void register(Long customerId, CustomerManagerRequest request) {
        // 활성 고객사와 외부 식별값의 유일성을 확인한다.
        Customer customer = customerRepository.findById(customerId).filter(Customer::getUseYn)
                .orElseThrow(() -> new BadRequestException("사용 가능한 고객사 없음"));

        // 외부 시스템의 담당자 키는 중복 저장하지 않는다.
        validateExternalPid(request.getExternalPid(), null);

        // 검증된 고객사 아래에 새 담당자를 연결한다.
        CustomerManager customerManager = CustomerManager.builder()
                .customer(customer)
                .externalPid(request.getExternalPid())
                .managerName(request.getManagerName())
                .departmentName(request.getDepartmentName())
                .positionName(request.getPositionName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .description(request.getDescription())
                .build();

        // 검증을 마친 새 행을 저장한다.
        customerManagerRepository.save(customerManager);
    }

    /**
     * 고객사 담당자 수정
     */
    @Transactional
    public void update(Long id, CustomerManagerUpdateRequest request) {
        // 없는 담당자의 수정 요청은 거부한다.
        CustomerManager customerManager = customerManagerRepository.findById(id)
                .orElseThrow(DataNotFoundException::new);

        // 변경된 외부 식별값이 다른 담당자와 충돌하는지 확인한다.
        validateExternalPid(request.getExternalPid(), customerManager);

        // 고객사 소속은 유지하고 담당자 연락 정보를 갱신한다.
        customerManager.update(customerManager.getCustomer(), request.getExternalPid(), request.getManagerName(), request.getDepartmentName(), request.getPositionName(), request.getEmail(), request.getPhoneNumber(), request.getDescription());
    }

    /**
     * 고객사 담당자 사용 여부 변경
     */
    @Transactional
    public void use(Long id, boolean useYn) {
        // 없는 담당자의 사용 상태는 변경할 수 없다.
        CustomerManager customerManager = customerManagerRepository.findById(id)
                .orElseThrow(DataNotFoundException::new);

        // 물리 삭제 대신 사용 상태를 변경한다.
        customerManager.changeUse(useYn);
    }

    /**
     * 고객사 담당자 소속 검증
     */
    @Transactional(readOnly = true)
    public CustomerManager validateForCustomer(Long managerId, Long customerId) {
        // 존재하고 사용 중인 담당자만 연결한다.
        CustomerManager manager = customerManagerRepository.findById(managerId)
                .filter(CustomerManager::getUseYn)
                .orElseThrow(() -> new BadRequestException("사용 가능한 고객사 담당자 없음"));

        // 다른 고객사의 담당자는 연결하지 않는다.
        if (!manager.getCustomer().getId().equals(customerId)) {
            throw new BadRequestException("고객사 담당자 소속 불일치");
        }

        return manager;
    }

    /**
     * 외부 담당자 ID 중복 검증
     */
    private void validateExternalPid(String externalPid, CustomerManager current) {
        // 외부 키가 입력되지 않았다면 중복 검사 대상이 없다.
        if (externalPid == null || externalPid.isBlank()) {
            return;
        }

        // 현재 담당자의 기존 키는 중복으로 보지 않는다.
        if (current != null && externalPid.equals(current.getExternalPid())) {
            return;
        }

        // 다른 담당자가 사용하는 외부 키는 저장하지 않는다.
        if (customerManagerRepository.existsByExternalPid(externalPid)) {
            throw new DuplicatedException("중복 외부 식별값");
        }
    }

}
