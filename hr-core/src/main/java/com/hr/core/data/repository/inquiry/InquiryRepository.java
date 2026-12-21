package com.hr.core.data.repository.inquiry;

import com.hr.core.data.model.entity.inquiry.Inquiry;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

/**
 * 문의 단건 조회와 QueryDSL 목록 검색을 제공한다.
 */
public interface InquiryRepository extends JpaRepository<Inquiry, Long>, InquiryRepositoryCustom {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Inquiry> findLockedById(Long id);
}
