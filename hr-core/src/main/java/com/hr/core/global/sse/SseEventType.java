package com.hr.core.global.sse;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 공통 SSE 이벤트의 종류와 화면 표시 설명이다.
 */
@Getter
@RequiredArgsConstructor
public enum SseEventType {

    CONNECTED("CONNECTED", "실시간 알림 연결 완료"),
    DATA_CHANGED("DATA_CHANGED", "화면 데이터 변경"),
    NOTIFICATION("NOTIFICATION", "사용자 알림"),
    AGENT_ACCOUNT_AUTH_CHANGED("AGENT_ACCOUNT_AUTH_CHANGED", "Agent 계정 인증 상태 변경"),
    AGENT_CHAT_EXECUTION_FINISHED("AGENT_CHAT_EXECUTION_FINISHED", "AI 대화 답변 완료 또는 실패"),
    INQUIRY_ANALYSIS_COMPLETED("INQUIRY_ANALYSIS_COMPLETED", "문의 분석 완료"),
    INQUIRY_REANALYSIS_FINISHED("INQUIRY_REANALYSIS_FINISHED", "문의 재분석 완료 또는 실패");

    private final String value;
    private final String description;
}
