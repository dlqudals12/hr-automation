package com.hr.customer.domain.group.controller;

import com.hr.customer.domain.group.dto.request.CustomerAssignment;
import com.hr.customer.domain.group.dto.request.GroupRequest;
import com.hr.customer.domain.group.dto.request.GroupUpdate;
import com.hr.customer.domain.group.dto.request.ManagerAssignment;
import com.hr.customer.domain.group.dto.request.MemberAssignment;
import com.hr.customer.domain.group.dto.response.GroupResponse;
import com.hr.customer.domain.group.service.AssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "담당 그룹", description = "담당 그룹 API")
@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignments;

    /**
     * 담당 그룹 목록을 반환한다.
     */
    @Operation(summary = "담당 그룹 목록을 반환한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping("/groups")
    public List<GroupResponse> groups() {
        return assignments.groups();
    }

    /**
     * 팀의 담당 그룹을 등록한다.
     */
    @Operation(summary = "팀의 담당 그룹을 등록한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PostMapping("/groups")
    public GroupResponse register(@Valid @RequestBody GroupRequest request) {
        return assignments.register(request);
    }

    /**
     * 관리자 요청의 그룹 변경을 서비스에 위임한다.
     */
    @Operation(summary = "관리자 요청의 그룹 변경을 서비스에 위임한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PutMapping("/groups/{id}")
    public GroupResponse update(@PathVariable Long id, @Valid @RequestBody GroupUpdate request) {
        return assignments.update(id, request);
    }

    /**
     * 팀이 일치하는 회원을 그룹에 배정한다.
     */
    @Operation(summary = "팀이 일치하는 회원을 그룹에 배정한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PostMapping("/members")
    public void registerMember(@Valid @RequestBody MemberAssignment request) {
        assignments.registerMember(request);
    }

    /**
     * 고객사를 그룹에 배정한다.
     */
    @Operation(summary = "고객사를 그룹에 배정한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PostMapping("/customers")
    public void registerCustomer(@Valid @RequestBody CustomerAssignment request) {
        assignments.registerCustomer(request);
    }

    /**
     * 고객사 한 곳의 주담당자를 설정한다.
     */
    @Operation(summary = "고객사 한 곳의 주담당자를 설정한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PostMapping("/managers")
    public void registerManager(@Valid @RequestBody ManagerAssignment request) {
        assignments.registerManager(request);
    }
}
