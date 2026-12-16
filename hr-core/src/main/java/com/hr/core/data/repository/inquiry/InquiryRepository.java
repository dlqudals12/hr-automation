package com.hr.core.data.repository.inquiry;

import com.hr.core.data.model.entity.inquiry.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 문의 단건 조회와 QueryDSL 목록 검색을 제공한다.
 */
public interface InquiryRepository extends JpaRepository<Inquiry, Long>, InquiryRepositoryCustom {
}
