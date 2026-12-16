package com.hr.ai.domain.analysis.service;

import com.hr.core.global.excutor.InitialAnalysisExecutor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

/**
 * 커밋된 문의의 최초 분석을 DB 트랜잭션 밖에서 호출한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InitialAnalysisDispatchService {

    private final ObjectProvider<InitialAnalysisExecutor> initialAnalysisExecutor;

    /**
     * 최초 분석 접수
     */
    public void enqueue(Long inquiryId) {
        // AI 실행 구현이 연결된 경우에만 분석을 접수한다.
        InitialAnalysisExecutor executor = initialAnalysisExecutor.getIfAvailable();

        if (executor == null) {
            log.info("AI 최초 분석 연결 대기: inquiryId={}", inquiryId);
            return;
        }

        // 세션·실행·결과 저장은 각각의 짧은 트랜잭션에서 처리한다.
        executor.analyzeInquiry(inquiryId);
    }
}
