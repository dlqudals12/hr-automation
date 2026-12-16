package com.hr.core.data.repository.inquiry;

import com.hr.core.data.model.entity.inquiry.QInquiryCategory;
import com.hr.core.data.dto.response.InquiryCategoryResponse;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 분류 관리 목록을 DTO로 투영하고 별도 건수 쿼리로 페이징한다.
 */
@Repository
@RequiredArgsConstructor
public class InquiryCategoryRepositoryImpl implements InquiryCategoryRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;
    private final QInquiryCategory category = QInquiryCategory.inquiryCategory;
    private final QInquiryCategory parent = new QInquiryCategory("parent");

    /**
     * 문의 카테고리 목록 검색
     */
    @Override
    public Page<InquiryCategoryResponse> search(String keyword, Boolean useYn, Pageable pageable) {
        // 화면에 표시할 분류 필드만 조회한다.
        List<InquiryCategoryResponse> content = jpaQueryFactory
                .select(Projections.bean(InquiryCategoryResponse.class, category.id,
                        parent.id.as("parentId"),
                        category.level, category.categoryCode, category.categoryName, category.description,
                        category.sortOrder, category.useYn))
                .from(category)
                .leftJoin(category.parentInquiryCategory, parent)
                .where(keywordContains(keyword), useYnEq(useYn))
                .orderBy(category.sortOrder.asc(), category.id.asc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // 페이지 제한 없이 동일한 검색 범위의 총 건수를 구한다.
        long total = Optional.ofNullable(jpaQueryFactory
                .select(category.count())
                .from(category)
                .where(keywordContains(keyword), useYnEq(useYn))
                .fetchOne()).orElse(0L);

        // 두 쿼리의 결과로 페이지를 구성한다.
        return new PageImpl<>(content, pageable, total);
    }

    /**
     * 검색어 포함 조건
     */
    private BooleanExpression keywordContains(String keyword) {
        return keyword == null || keyword.isBlank() ? null : category.categoryName.containsIgnoreCase(keyword.trim());
    }

    /**
     * 사용 여부 조건
     */
    private BooleanExpression useYnEq(Boolean useYn) {
        return useYn == null ? null : category.useYn.eq(useYn);
    }
}
