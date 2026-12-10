package com.hr.inquiry.data.repository.inquiry;

import com.hr.core.data.model.entity.inquiry.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 문의 기본 저장과 출처·외부 ID 중복 확인을 담당하며 동적 검색은 Custom에 위임한다.
 */
public interface InquiryRepository extends JpaRepository<Inquiry, Long>, InquiryRepositoryCustom {
    boolean existsBySourceTypeAndExternalId(com.hr.core.data.model.entity.inquiry.SourceType sourceType, String externalId);
}
