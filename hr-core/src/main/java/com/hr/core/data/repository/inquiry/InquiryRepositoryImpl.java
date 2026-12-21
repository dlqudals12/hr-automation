package com.hr.core.data.repository.inquiry;

import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import com.hr.core.data.model.entity.inquiry.InquiryScope;
import com.hr.core.data.model.entity.inquiry.QInquiry;
import com.hr.core.data.model.entity.inquiry.QInquiryCategory;
import com.hr.core.data.model.entity.project.QProject;
import com.hr.core.data.model.entity.user.QUser;
import com.hr.core.data.dto.InquirySearchCondition;
import com.hr.core.data.dto.response.InquiryListResponse;
import com.querydsl.core.types.Projections;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.EnumMap;
import java.time.LocalDate;

/**
 * 문의 접근 범위와 검색 조건을 목록·건수 쿼리에 동일하게 적용한다.
 */
@Repository
@RequiredArgsConstructor
public class InquiryRepositoryImpl implements InquiryRepositoryCustom {

    private final JPAQueryFactory jpaQueryFactory;
    private final QInquiry inquiry = QInquiry.inquiry;
    private final QProject project = QProject.project;
    private final QInquiryCategory category = QInquiryCategory.inquiryCategory;
    private final QUser assignee = QUser.user;

    /**
     * 문의 목록 검색
     */
    @Override
    public Page<InquiryListResponse> search(InquirySearchCondition condition, Pageable pageable) {
        // 필요한 목록 필드만 DTO로 조회해 Entity 노출을 막는다.
        List<InquiryListResponse> content = jpaQueryFactory
                .select(Projections.bean(InquiryListResponse.class,
                        inquiry.id, project.id.as("projectId"), project.customer.id.as("customerId"),
                        category.id.as("categoryId"), assignee.id.as("userId"), inquiry.title,
                        inquiry.inquiryStatus, inquiry.createdAt))
                .from(inquiry)
                .join(inquiry.project, project)
                .leftJoin(inquiry.inquiryCategory, category)
                .leftJoin(inquiry.user, assignee)
                .where(inquiry.useYn.isTrue(), scopeEq(condition.getScope(), condition.getUserId(), condition.getGroupId()),
                        customerIdEq(condition.getCustomerId()), projectIdEq(condition.getProjectId()),
                        categoryIdEq(condition.getCategoryId()), assigneeIdEq(condition.getAssigneeId()),
                        inquiryStatusEq(condition.getInquiryStatus()), keywordContains(condition.getKeyword()),
                        receivedFrom(condition.getReceivedFrom()), receivedTo(condition.getReceivedTo()))
                .orderBy(inquiry.id.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // 페이지 제한을 제외한 같은 조건으로 전체 건수를 계산한다.
        long total = Optional.ofNullable(jpaQueryFactory
                .select(inquiry.count())
                .from(inquiry)
                .join(inquiry.project, project)
                .where(inquiry.useYn.isTrue(), scopeEq(condition.getScope(), condition.getUserId(), condition.getGroupId()),
                        customerIdEq(condition.getCustomerId()), projectIdEq(condition.getProjectId()),
                        categoryIdEq(condition.getCategoryId()), assigneeIdEq(condition.getAssigneeId()),
                        inquiryStatusEq(condition.getInquiryStatus()), keywordContains(condition.getKeyword()),
                        receivedFrom(condition.getReceivedFrom()), receivedTo(condition.getReceivedTo()))
                .fetchOne()).orElse(0L);

        // 페이지 내용과 전체 건수를 함께 반환한다.
        return new PageImpl<>(content, pageable, total);
    }

    /**
     * 문의 상태별 건수 조회
     */
    @Override
    public Map<InquiryStatus, Long> statusCounts() {
        // SELECT와 결과 추출에 동일한 집계 표현식을 사용한다.
        NumberExpression<Long> count = inquiry.count();

        // 사용 중인 문의의 상태별 건수를 한 번에 조회한다.
        List<Tuple> rows = jpaQueryFactory
                .select(inquiry.inquiryStatus, count)
                .from(inquiry)
                .where(inquiry.useYn.isTrue())
                .groupBy(inquiry.inquiryStatus)
                .fetch();

        // 조회된 집계 행을 상태별 값으로 매핑한다.
        Map<InquiryStatus, Long> counts = new EnumMap<>(InquiryStatus.class);

        // DB가 반환한 상태만 조회 결과에 담는다.
        for (Tuple row : rows) {
            counts.put(row.get(inquiry.inquiryStatus), row.get(count));
        }

        return counts;
    }

    /**
     * 문의 조회 범위 조건
     */
    private BooleanExpression scopeEq(InquiryScope scope, Long userId, Long groupId) {
        // 전체 조회는 담당 범위 조건을 추가하지 않는다.
        if (scope == InquiryScope.ALL) {
            return null;
        }

        // 내 문의는 내부 담당자 기준으로 제한한다.
        if (scope == InquiryScope.MY) {
            return inquiry.user.id.eq(userId);
        }

        // 나머지 범위는 현재 담당 그룹으로 제한한다.
        return groupId == null ? inquiry.id.isNull() : project.teamGroup.id.eq(groupId);
    }

    /**
     * 프로젝트 ID 조건
     */
    private BooleanExpression projectIdEq(Long projectId) {
        return projectId == null ? null : inquiry.project.id.eq(projectId);
    }

    /**
     * 고객사 ID 조건
     */
    private BooleanExpression customerIdEq(Long customerId) {
        return customerId == null ? null : project.customer.id.eq(customerId);
    }

    /**
     * 카테고리 ID 조건
     */
    private BooleanExpression categoryIdEq(Long categoryId) {
        return categoryId == null ? null : inquiry.inquiryCategory.id.eq(categoryId);
    }

    /**
     * 담당자 ID 조건
     */
    private BooleanExpression assigneeIdEq(Long assigneeId) {
        return assigneeId == null ? null : inquiry.user.id.eq(assigneeId);
    }

    /**
     * 문의 상태 조건
     */
    private BooleanExpression inquiryStatusEq(InquiryStatus inquiryStatus) {
        return inquiryStatus == null ? null : inquiry.inquiryStatus.eq(inquiryStatus);
    }

    /**
     * 검색어 포함 조건
     */
    private BooleanExpression keywordContains(String keyword) {
        return keyword == null || keyword.isBlank() ? null : inquiry.title.containsIgnoreCase(keyword.trim());
    }

    /**
     * 접수 시작일 조건
     */
    private BooleanExpression receivedFrom(LocalDate from) {
        return from == null ? null : inquiry.createdAt.goe(from.atStartOfDay());
    }

    /**
     * 접수 종료일 조건
     */
    private BooleanExpression receivedTo(LocalDate to) {
        return to == null ? null : inquiry.createdAt.lt(to.plusDays(1).atStartOfDay());
    }
}
