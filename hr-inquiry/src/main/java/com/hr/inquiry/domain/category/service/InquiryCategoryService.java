package com.hr.inquiry.domain.category.service;

import com.hr.core.global.exception.BadRequestException;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.exception.DuplicatedException;
import com.hr.core.data.model.entity.inquiry.InquiryCategory;
import com.hr.core.data.repository.inquiry.InquiryCategoryRepository;
import com.hr.inquiry.domain.category.dto.request.InquiryCategoryRequest;
import com.hr.inquiry.domain.category.dto.request.InquiryCategoryUpdateRequest;
import com.hr.core.data.dto.response.InquiryCategoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 문의 카테고리의 계층 관계와 관리 변경을 검증한다.
 */
@Service
@RequiredArgsConstructor
public class InquiryCategoryService {
    private final InquiryCategoryRepository inquiryCategoryRepository;

    /**
     * 문의 카테고리 목록 조회
     */
    @Transactional(readOnly = true)
    public Page<InquiryCategoryResponse> categories(String keyword, Boolean useYn, Pageable pageable) {
        // 목록과 총 건수는 Repository의 동일 조건으로 가져온다.
        return inquiryCategoryRepository.search(keyword, useYn, pageable);
    }

    /**
     * 문의 카테고리 선택 목록 조회
     */
    @Transactional(readOnly = true)
    public List<InquiryCategoryResponse> options() {
        // 비활성 분류를 입력 후보에서 제외한다.
        return inquiryCategoryRepository.findByUseYnTrueOrderBySortOrderAscIdAsc().stream()
                .map(InquiryCategoryResponse::from).toList();
    }

    /**
     * 문의 카테고리 등록
     */
    @Transactional
    public void register(InquiryCategoryRequest request) {
        // 동일한 업무 코드를 재사용하지 않는다.
        if (inquiryCategoryRepository.existsByCategoryCode(request.getCategoryCode())) {
            throw new DuplicatedException("중복 카테고리 코드");
        }

        // 상위 분류가 있으면 실제 계층 깊이를 계산한다.
        InquiryCategory parent = parent(request.getParentId(), null);
        int level = parent == null ? 1 : parent.getLevel() + 1;

        // 검증된 계층 정보만 저장한다.
        inquiryCategoryRepository.save(InquiryCategory.builder()
                .parentInquiryCategory(parent)
                .level(level)
                .categoryCode(request.getCategoryCode())
                .categoryName(request.getCategoryName())
                .description(request.getDescription())
                .sortOrder(request.getSortOrder())
                .build());
    }

    /**
     * 문의 카테고리 수정
     */
    @Transactional
    public void update(InquiryCategoryUpdateRequest request) {
        // 변경 대상이 있는지 확인한다.
        InquiryCategory category = inquiryCategoryRepository.findById(request.getId())
                .orElseThrow(DataNotFoundException::new);

        // 자신의 하위로 이동하는 순환을 막는다.
        InquiryCategory parent = parent(request.getParentId(), category.getId());
        int level = parent == null ? 1 : parent.getLevel() + 1;

        // 상위 분류의 깊이를 반영한다.
        category.update(parent, level, request.getCategoryName(),
                request.getDescription(), request.getSortOrder());
    }

    /**
     * 문의 카테고리 사용 여부 변경
     */
    @Transactional
    public void use(Long id, boolean useYn) {
        // 변경 대상이 있는지 확인한다.
        InquiryCategory category = inquiryCategoryRepository.findById(id)
                .orElseThrow(DataNotFoundException::new);

        // 비활성 상위 분류 아래에 선택 가능한 항목을 두지 않는다.
        category.changeUse(useYn);
    }

    /**
     * 카테고리 계층 계산
     */
    private InquiryCategory parent(Long parentId, Long currentId) {
        // 최상위 분류는 레벨 1을 사용한다.
        if (parentId == null) {
            return null;
        }

        // 직접 자기 자신을 부모로 지정할 수 없다.
        if (parentId.equals(currentId)) {
            throw new BadRequestException("자신을 상위 카테고리로 지정할 수 없음");
        }

        // 존재하고 사용 중인 상위 분류만 연결한다.
        InquiryCategory parent = inquiryCategoryRepository.findById(parentId)
                .filter(InquiryCategory::getUseYn)
                .orElseThrow(() -> new BadRequestException("사용 가능한 상위 카테고리 없음"));

        // 상위 분류가 변경 대상의 하위인지 확인한다.
        InquiryCategory ancestor = parent.getParentInquiryCategory();
        while (ancestor != null) {
            if (ancestor.getId().equals(currentId)) {
                throw new BadRequestException("하위 카테고리로 이동할 수 없음");
            }
            ancestor = ancestor.getParentInquiryCategory();
        }

        return parent;
    }
}
