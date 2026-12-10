package com.hr.inquiry.data.repository.inquiry;

import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import com.hr.core.data.model.entity.inquiry.QInquiry;
import com.hr.core.data.model.entity.inquiry.SourceType;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;

import java.util.Set;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * QueryDSL로 문의 목록과 전체 건수를 같은 조건으로 계산한다.
 */
public class InquiryRepositoryImpl implements InquiryRepositoryCustom {

    private final JPAQueryFactory queries;

    public InquiryRepositoryImpl(EntityManager entityManager) {
        this.queries = new JPAQueryFactory(entityManager);
    }

    /**
     * 로그인 범위와 선택 필터로 문의를 동적 검색한다.
     */
    @Override
    public Page<Inquiry> search(Set<Long> customerIds, Long customerId, InquiryStatus status,
                                          SourceType sourceType, String keyword, Pageable pageable) {
        QInquiry inquiry = QInquiry.inquiry;
        BooleanBuilder where = new BooleanBuilder(inquiry.customerId.in(customerIds));
        if (customerId != null) where.and(inquiry.customerId.eq(customerId));
        if (status != null) where.and(inquiry.inquiryStatus.eq(status));
        if (sourceType != null) where.and(inquiry.sourceType.eq(sourceType));
        if (keyword != null && !keyword.isBlank()) where.and(inquiry.title.containsIgnoreCase(keyword));

        var rows = queries.selectFrom(inquiry).where(where).orderBy(inquiry.receivedAt.desc())
                .offset(pageable.getOffset()).limit(pageable.getPageSize()).fetch();
        Long total = queries.select(inquiry.count()).from(inquiry).where(where).fetchOne();
        return new PageImpl<>(rows, pageable, total == null ? 0 : total);
    }

    /**
     * 목록 페이지 크기와 무관하게 전체 허용 범위의 상태별 건수를 집계한다.
     */
    @Override
    public Map<InquiryStatus, Long> countByStatus(Set<Long> customerIds, Long customerId) {
        QInquiry inquiry = QInquiry.inquiry;
        BooleanBuilder where = new BooleanBuilder(inquiry.customerId.in(customerIds));

        if (customerId != null) {
            where.and(inquiry.customerId.eq(customerId));
        }

        var count = inquiry.count();

        return queries.select(inquiry.inquiryStatus, count)
                .from(inquiry)
                .where(where)
                .groupBy(inquiry.inquiryStatus)
                .fetch()
                .stream()
                .collect(Collectors.toMap(row -> row.get(inquiry.inquiryStatus), row -> row.get(count)));
    }
}
