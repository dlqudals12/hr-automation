package com.hr.customer.domain.group.service;

import com.hr.core.data.model.entity.customer.CustomerGroup;
import com.hr.core.data.model.entity.customer.CustomerManager;
import com.hr.core.data.model.entity.customer.GroupCustomer;
import com.hr.core.data.model.entity.customer.GroupMember;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.customer.data.repository.group.CustomerGroupRepository;
import com.hr.customer.data.repository.group.CustomerManagerRepository;
import com.hr.customer.data.repository.customer.CustomerRepository;
import com.hr.customer.data.repository.group.GroupCustomerRepository;
import com.hr.customer.data.repository.group.GroupMemberRepository;
import com.hr.customer.domain.group.dto.request.CustomerAssignment;
import com.hr.customer.domain.group.dto.request.GroupRequest;
import com.hr.customer.domain.group.dto.request.GroupUpdate;
import com.hr.customer.domain.group.dto.request.ManagerAssignment;
import com.hr.customer.domain.group.dto.request.MemberAssignment;
import com.hr.customer.domain.group.dto.response.GroupResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final CustomerGroupRepository groups;
    private final GroupMemberRepository members;
    private final GroupCustomerRepository groupCustomers;
    private final CustomerManagerRepository managers;
    private final CustomerRepository customers;
    private final ActorDirectory actors;

    /**
     * 그룹 목록을 관리자 화면에 제공한다.
     */
    @Transactional(readOnly = true)
    public List<GroupResponse> groups() {
        return groups.findAll().stream().map(GroupResponse::from).toList();
    }

    /**
     * 특정 팀을 담당할 그룹을 등록한다.
     */
    @Transactional
    public GroupResponse register(GroupRequest request) {
        if (!actors.teamExists(request.getTeamId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "활성 팀 없음");
        }
        CustomerGroup group = CustomerGroup.builder()
                .teamId(request.getTeamId())
                .groupName(request.getGroupName())
                .description(request.getDescription())
                .build();
        return GroupResponse.from(groups.save(group));
    }

    /**
     * 그룹 설명과 사용 상태를 변경해 과거 배정의 접근 여부를 제어한다.
     */
    @Transactional
    public GroupResponse update(Long id, GroupUpdate request) {
        CustomerGroup group = groups.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        group.update(request.getGroupName(), request.getDescription(), request.isEnabledYn());
        return GroupResponse.from(group);
    }

    /**
     * 그룹과 회원의 팀을 대조한 뒤 백업 구성원을 추가한다.
     */
    @Transactional
    public void registerMember(MemberAssignment request) {
        CustomerGroup group = groups.findById(request.getGroupId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        // 다른 팀 회원을 추가하면 고객사 접근 범위가 섞이므로 저장 전에 팀을 비교한다.
        if (!group.getTeamId().equals(actors.teamIdByUserId(request.getUserId()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "팀 불일치");
        }
        if (members.existsByGroupIdAndUserId(group.getId(), request.getUserId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "중복 배정");
        }
        GroupMember member = GroupMember.builder()
                .groupId(group.getId())
                .userId(request.getUserId())
                .build();
        members.save(member);
    }

    /**
     * 그룹과 고객사 존재를 검사한 뒤 담당 고객사를 추가한다.
     */
    @Transactional
    public void registerCustomer(CustomerAssignment request) {
        if (!groups.existsById(request.getGroupId()) || !customers.existsById(request.getCustomerId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "그룹 또는 고객사 없음");
        }
        if (groupCustomers.existsByGroupIdAndCustomerId(request.getGroupId(), request.getCustomerId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "중복 배정");
        }
        GroupCustomer assignment = GroupCustomer.builder()
                .groupId(request.getGroupId())
                .customerId(request.getCustomerId())
                .build();
        groupCustomers.save(assignment);
    }

    /**
     * 고객사별 단일 주담당자를 추가한다.
     */
    @Transactional
    public void registerManager(ManagerAssignment request) {
        // 동일 고객사 배정을 한 트랜잭션씩 처리해 두 관리자가 동시에 주담당자를 만들 수 없게 한다.
        customers.findLocked(request.getCustomerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "고객사 없음"));
        // 활성 회원인지 확인하고, 중복은 사전 검사와 DB UNIQUE 제약으로 함께 차단한다.
        actors.teamIdByUserId(request.getUserId());
        if (managers.findByCustomerId(request.getCustomerId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "주담당자 이미 존재");
        }
        CustomerManager manager = CustomerManager.builder()
                .customerId(request.getCustomerId())
                .userId(request.getUserId())
                .build();
        managers.save(manager);
    }
}
