package com.hr.core.data.repository.inquiry;

import com.hr.core.data.model.entity.inquiry.InquiryCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 문의 분류의 코드 중복과 선택 가능한 항목을 조회한다.
 */
public interface InquiryCategoryRepository extends JpaRepository<InquiryCategory, Long>, InquiryCategoryRepositoryCustom {

    boolean existsByCategoryCode(String categoryCode);

    List<InquiryCategory> findByUseYnTrueOrderBySortOrderAscIdAsc();

}
