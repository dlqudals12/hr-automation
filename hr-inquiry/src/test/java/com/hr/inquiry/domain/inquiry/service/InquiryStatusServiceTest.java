package com.hr.inquiry.domain.inquiry.service;

import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.inquiry.InquiryHistory;
import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import com.hr.core.data.model.entity.inquiry.SourceType;
import com.hr.core.global.contract.CustomerAccess;
import com.hr.inquiry.data.repository.inquiry.InquiryHistoryRepository;
import com.hr.inquiry.data.repository.inquiry.InquiryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.ArgumentCaptor;

class InquiryStatusServiceTest {

    private final InquiryRepository inquiries = mock(InquiryRepository.class);
    private final InquiryHistoryRepository histories = mock(InquiryHistoryRepository.class);
    private final CustomerAccess access = mock(CustomerAccess.class);
    private final InquiryService service = new InquiryService(inquiries, histories, access);

    /**
     * 단순 문의는 중간 단계 없이 완료할 수 있고 변경 시각과 이력을 함께 기록한다.
     */
    @Test
    void skipsIntermediateStatesAndWritesHistory() {
        Inquiry inquiry = inquiry();
        when(inquiries.findById(11L)).thenReturn(Optional.of(inquiry));
        allowCustomer();

        var result = service.changeStatus(11L, InquiryStatus.COMPLETED, "tester");

        assertEquals(InquiryStatus.COMPLETED, result.getInquiryStatus());
        assertNotNull(result.getStatusChangedAt());
        ArgumentCaptor<InquiryHistory> saved = ArgumentCaptor.forClass(InquiryHistory.class);
        verify(histories).save(saved.capture());
        assertEquals(InquiryStatus.RECEIVED, saved.getValue().getPreviousStatus());
        assertEquals(InquiryStatus.COMPLETED, saved.getValue().getInquiryStatus());
        assertEquals("tester", saved.getValue().getChangedBy());
        assertEquals(result.getStatusChangedAt(), saved.getValue().getChangedAt());
    }

    /**
     * 현재와 같은 상태는 변경과 중복 이력 저장을 거절한다.
     */
    @Test
    void rejectsDuplicateStatus() {
        when(inquiries.findById(11L)).thenReturn(Optional.of(inquiry()));
        allowCustomer();

        ResponseStatusException failure = assertThrows(ResponseStatusException.class,
                () -> service.changeStatus(11L, InquiryStatus.RECEIVED, "tester"));

        assertEquals(HttpStatus.CONFLICT, failure.getStatusCode());
        verify(histories, never()).save(any());
    }

    /**
     * 고객사 접근 권한이 없는 사용자는 상태를 바꿀 수 없다.
     */
    @Test
    void rejectsUnauthorizedChange() {
        when(inquiries.findById(11L)).thenReturn(Optional.of(inquiry()));
        when(access.customerExists(5L)).thenReturn(true);
        when(access.customerIds("tester", "ALL")).thenReturn(Set.of());

        ResponseStatusException failure = assertThrows(ResponseStatusException.class,
                () -> service.changeStatus(11L, InquiryStatus.RESOLVED, "tester"));

        assertEquals(HttpStatus.FORBIDDEN, failure.getStatusCode());
        verify(histories, never()).save(any());
    }

    private Inquiry inquiry() {
        Inquiry inquiry = Inquiry.builder()
                .customerId(5L)
                .sourceType(SourceType.ETC)
                .title("단순 문의")
                .content("내용")
                .build();
        ReflectionTestUtils.setField(inquiry, "id", 11L);
        return inquiry;
    }

    private void allowCustomer() {
        when(access.customerExists(5L)).thenReturn(true);
        when(access.customerIds("tester", "ALL")).thenReturn(Set.of(5L));
    }
}
