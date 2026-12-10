package com.hr.inquiry.domain.inquiry.controller;

import com.hr.core.global.contract.CustomerAccess;
import com.hr.inquiry.data.repository.inquiry.InquiryRepository;
import com.hr.inquiry.data.repository.inquiry.InquiryHistoryRepository;
import com.hr.inquiry.domain.inquiry.service.InquiryService;
import com.hr.inquiry.domain.inquiry.dto.request.InquiryRequest;
import com.hr.core.data.model.entity.inquiry.SourceType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class InquiryControllerTest {
    /**
     * 임의 고객사 ID를 넣은 등록은 로그인 범위 밖이면 거절한다.
     */
    @Test void rejectsUnauthorizedCustomer() {
        InquiryRepository inquiries = mock(InquiryRepository.class);
        CustomerAccess access = mock(CustomerAccess.class);
        when(access.customerExists(7L)).thenReturn(true);
        when(access.customerIds("tester", "ALL")).thenReturn(Set.of(5L));

        InquiryService service = new InquiryService(inquiries, mock(InquiryHistoryRepository.class), access);
        var request = new InquiryRequest(7L, null, null, SourceType.ETC, null, "제목", "내용");
        var auth = new UsernamePasswordAuthenticationToken("tester", null);
        ResponseStatusException failure = assertThrows(ResponseStatusException.class, () -> service.register(request, auth.getName()));
        assertEquals(HttpStatus.FORBIDDEN, failure.getStatusCode());
        verifyNoInteractions(inquiries);
    }

    /**
     * 고객사와 다른 프로젝트 연결은 거절한다.
     */
    @Test void rejectsProjectMismatch() {
        InquiryRepository inquiries = mock(InquiryRepository.class);
        CustomerAccess access = mock(CustomerAccess.class);
        when(access.customerExists(5L)).thenReturn(true);
        when(access.customerIds("tester", "ALL")).thenReturn(Set.of(5L));

        InquiryService service = new InquiryService(inquiries, mock(InquiryHistoryRepository.class), access);
        var request = new InquiryRequest(5L, 9L, null, SourceType.ETC, null, "제목", "내용");
        var auth = new UsernamePasswordAuthenticationToken("tester", null);
        ResponseStatusException failure = assertThrows(ResponseStatusException.class, () -> service.register(request, auth.getName()));
        assertEquals(HttpStatus.BAD_REQUEST, failure.getStatusCode());
        verifyNoInteractions(inquiries);
    }
}
