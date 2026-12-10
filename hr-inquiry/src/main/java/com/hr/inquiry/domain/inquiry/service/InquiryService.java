package com.hr.inquiry.domain.inquiry.service;

import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.inquiry.InquiryHistory;
import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import com.hr.core.data.model.entity.inquiry.SourceType;
import com.hr.core.global.contract.CustomerAccess;
import com.hr.inquiry.data.repository.inquiry.InquiryRepository;
import com.hr.inquiry.data.repository.inquiry.InquiryHistoryRepository;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryRequest;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryHistoryResponse;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryUpdateRequest;
import com.hr.inquiry.domain.inquiry.dto.response.InquiryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class InquiryService {

    private final InquiryRepository inquiries;
    private final InquiryHistoryRepository histories;
    private final CustomerAccess access;

    /**
     * 접근 가능한 전체 문의를 페이지와 무관하게 상태별로 집계한다.
     */
    @Transactional(readOnly = true)
    public Map<InquiryStatus, Long> statusCounts(String loginId, String scope, Long customerId) {
        Set<Long> ids = access.customerIds(loginId, scope);
        Map<InquiryStatus, Long> counts = new EnumMap<>(InquiryStatus.class);

        Arrays.stream(InquiryStatus.values()).forEach(status -> counts.put(status, 0L));
        if (!ids.isEmpty() && (customerId == null || ids.contains(customerId))) {
            counts.putAll(inquiries.countByStatus(ids, customerId));
        }

        return counts;
    }

    /**
     * 로그인 회원의 고객사 범위를 계산한 뒤 QueryDSL 검색을 실행한다.
     */
    @Transactional(readOnly = true)
    public Page<InquiryResponse> inquiries(String loginId, String scope, Long customerId, InquiryStatus status,
                                           SourceType sourceType, String keyword, int page, int size) {
        // 클라이언트가 전달한 scope는 범위 선택일 뿐이며 실제 고객사 PK 목록은 서버에서 산출한다.
        Set<Long> ids = access.customerIds(loginId, scope);
        if (ids.isEmpty()) {
            return Page.empty();
        }
        if (page < 0 || size < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "잘못된 페이지");
        }
        return inquiries.search(ids, customerId, status, sourceType, keyword,
                PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "receivedAt")))
                .map(InquiryResponse::from);
    }

    /**
     * 접근 가능한 고객사의 문의 상세만 반환한다.
     */
    @Transactional(readOnly = true)
    public InquiryResponse inquiry(Long id, String loginId) {
        Inquiry inquiry = inquiries.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        requireAccess(loginId, inquiry.getCustomerId());
        return InquiryResponse.from(inquiry);
    }

    /**
     * 상세 조회와 같은 고객사 권한을 확인한 뒤 상태 이력을 반환한다.
     */
    @Transactional(readOnly = true)
    public List<InquiryHistoryResponse> histories(Long id, String loginId) {
        inquiry(id, loginId);
        return histories.findByInquiryIdOrderByChangedAtDesc(id).stream()
                .map(InquiryHistoryResponse::from)
                .toList();
    }

    /**
     * 고객사 권한과 프로젝트 관계를 확인한 뒤 수동 문의를 등록한다.
     */
    @Transactional
    public InquiryResponse register(InquiryRequest request, String loginId) {
        requireAccess(loginId, request.getCustomerId());
        requireProject(request.getProjectId(), request.getCustomerId());
        // 외부 ID가 없는 수동 문의는 중복 키 검사 대상이 아니다.
        if (request.getExternalId() != null && inquiries.existsBySourceTypeAndExternalId(request.getSourceType(), request.getExternalId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "중복 외부 문의");
        }
        Inquiry inquiry = Inquiry.builder()
                .customerId(request.getCustomerId())
                .projectId(request.getProjectId())
                .assigneeId(request.getAssigneeId())
                .sourceType(request.getSourceType())
                .externalId(request.getExternalId())
                .title(request.getTitle())
                .content(request.getContent())
                .build();
        Inquiry saved = inquiries.save(inquiry);
        histories.save(InquiryHistory.builder()
                .inquiryId(saved.getId())
                .inquiryStatus(InquiryStatus.RECEIVED)
                .changedBy(loginId)
                .changedAt(saved.getStatusChangedAt())
                .build());

        return InquiryResponse.from(saved);
    }

    /**
     * 접근 권한과 프로젝트 소속을 다시 검증한 뒤 문의 내용을 수정한다.
     */
    @Transactional
    public InquiryResponse update(Long id, InquiryUpdateRequest request, String loginId) {
        Inquiry inquiry = inquiries.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        requireAccess(loginId, inquiry.getCustomerId());
        requireProject(request.getProjectId(), inquiry.getCustomerId());
        inquiry.update(request.getProjectId(), request.getAssigneeId(), request.getTitle(), request.getContent());
        return InquiryResponse.from(inquiry);
    }

    /**
     * 상태 변경과 이력 저장을 한 트랜잭션에서 완료한다. 중간 단계는 강제하지 않는다.
     */
    @Transactional
    public InquiryResponse changeStatus(Long id, InquiryStatus nextStatus, String loginId) {
        Inquiry inquiry = inquiries.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        requireAccess(loginId, inquiry.getCustomerId());

        if (nextStatus == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "문의 상태는 필수입니다.");
        }
        if (inquiry.getInquiryStatus() == nextStatus) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 적용된 문의 상태입니다.");
        }

        InquiryStatus previousStatus = inquiry.getInquiryStatus();
        LocalDateTime changedAt = LocalDateTime.now();
        inquiry.changeStatus(nextStatus, changedAt);
        histories.save(InquiryHistory.builder()
                .inquiryId(inquiry.getId())
                .previousStatus(previousStatus)
                .inquiryStatus(nextStatus)
                .changedBy(loginId)
                .changedAt(changedAt)
                .build());

        return InquiryResponse.from(inquiry);
    }

    /**
     * 저장과 조회 모두 동일한 고객사 권한 규칙을 적용한다.
     */
    private void requireAccess(String loginId, Long customerId) {
        if (!access.customerExists(customerId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "고객사 없음");
        }
        if (!access.customerIds(loginId, "ALL").contains(customerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    /**
     * 다른 고객사의 프로젝트를 연결하는 잘못된 참조를 차단한다.
     */
    private void requireProject(Long projectId, Long customerId) {
        if (projectId != null && !access.projectBelongsTo(projectId, customerId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "프로젝트 고객사 불일치");
        }
    }
}
