package com.hr.customer.domain.customer.service;

import com.hr.core.global.contract.ActorDirectory;
import com.hr.core.global.contract.CustomerAccess;
import com.hr.customer.data.repository.group.CustomerGroupRepository;
import com.hr.customer.data.repository.group.CustomerManagerRepository;
import com.hr.customer.data.repository.customer.CustomerRepository;
import com.hr.customer.data.repository.group.GroupCustomerRepository;
import com.hr.customer.data.repository.group.GroupMemberRepository;
import com.hr.customer.data.repository.project.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerAccessService implements CustomerAccess {

    private final ActorDirectory actors;
    private final CustomerRepository customers;
    private final ProjectRepository projects;
    private final CustomerManagerRepository managers;
    private final GroupMemberRepository members;
    private final GroupCustomerRepository assignments;
    private final CustomerGroupRepository groups;

    /**
     * 로그인 회원의 실제 고객사 범위를 계산한다.
     */
    @Override
    public Set<Long> customerIds(String loginId, String scope) {
        Long userId = actors.userId(loginId);
        if (actors.admin(loginId) && "ALL".equals(scope)) {
            return customers.findAll().stream().map(c -> c.getId()).collect(Collectors.toSet());
        }

        Set<Long> my = managers.findByUserId(userId).stream().map(m -> m.getCustomerId()).collect(Collectors.toSet());
        if ("MY".equals(scope)) {
            return my;
        }
        if (!"GROUP".equals(scope) && !"ALL".equals(scope)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "지원하지 않는 범위");
        }

        // 비활성 그룹의 기존 배정은 더 이상 문의 접근 권한으로 사용하지 않는다.
        Set<Long> memberGroupIds = members.findByUserId(userId).stream().map(m -> m.getGroupId()).collect(Collectors.toSet());
        Set<Long> groupIds = groups.findAllById(memberGroupIds).stream().filter(g -> g.isEnabledYn())
                .map(g -> g.getId()).collect(Collectors.toSet());
        if (groupIds.isEmpty()) {
            return my;
        }
        Set<Long> group = assignments.findByGroupIdIn(groupIds).stream().map(a -> a.getCustomerId()).collect(Collectors.toSet());
        group.addAll(my);
        return group;
    }

    /**
     * 프로젝트가 해당 고객사에 속하는지 확인한다.
     */
    @Override
    public boolean projectBelongsTo(Long projectId, Long customerId) {
        return projects.findById(projectId).map(p -> p.isEnabledYn() && p.getCustomerId().equals(customerId)).orElse(false);
    }

    /**
     * 활성 고객사인지 확인한다.
     */
    @Override
    public boolean customerExists(Long customerId) {
        return customers.findById(customerId).map(c -> c.isEnabledYn()).orElse(false);
    }
}
