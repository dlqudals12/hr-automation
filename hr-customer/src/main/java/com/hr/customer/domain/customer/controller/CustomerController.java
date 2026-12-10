package com.hr.customer.domain.customer.controller;

import com.hr.customer.domain.customer.dto.request.CustomerRequest;
import com.hr.customer.domain.customer.dto.request.CustomerUpdate;
import com.hr.customer.domain.customer.dto.response.CustomerResponse;
import com.hr.customer.domain.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "고객사", description = "고객사 API")
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customers;

    /**
     * 고객사 목록을 반환한다.
     */
    @Operation(summary = "고객사 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping
    public List<CustomerResponse> customers(Authentication authentication) {
        return customers.customers(authentication.getName());
    }

    /**
     * 중복 코드를 검사하고 고객사를 등록한다.
     */
    @Operation(summary = "중복 코드를 검사하고 고객사를 등록한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PostMapping
    public CustomerResponse register(@Valid @RequestBody CustomerRequest request) {
        return customers.register(request);
    }

    /**
     * 고객사 정보를 변경한다.
     */
    @Operation(summary = "고객사 정보를 변경한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody CustomerUpdate request) {
        return customers.update(id, request);
    }
}
