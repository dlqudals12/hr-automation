package com.hr.automation.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Locale;

/**
 * API 요청과 응답의 기본 정보 및 처리 시간을 기록한다.
 */
@Slf4j
@Component
public class HttpAccessLogInterceptor implements HandlerInterceptor {

    private static final String STARTED_AT = HttpAccessLogInterceptor.class.getName() + ".startedAt";

    /**
     * API 요청 기록
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 응답까지 걸린 시간을 같은 요청에서 계산한다.
        request.setAttribute(STARTED_AT, System.nanoTime());

        // 인증값을 가린 헤더와 조회 조건으로 호출 맥락을 남긴다.
        log.info("HTTP 요청\n  method: {}\n  path: {}\n  headers:{}\n  parameters:{}",
                request.getMethod(), request.getRequestURI(), headers(request), parameters(request));

        return true;
    }

    /**
     * API 응답 기록
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception exception) {
        // 요청 시작 시각이 있으면 응답까지의 경과 시간을 계산한다.
        Object startedAt = request.getAttribute(STARTED_AT);
        long elapsedMs = startedAt instanceof Long start
                ? TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) : 0L;

        // 최종 상태와 응답 헤더를 요청 정보와 같은 형식으로 확인한다.
        log.info("HTTP 응답\n  method: {}\n  path: {}\n  status: {}\n  elapsedMs: {}\n  headers:{}",
                request.getMethod(), request.getRequestURI(), response.getStatus(), elapsedMs, headers(response));
    }

    /**
     * 요청 헤더 정리
     */
    private String headers(HttpServletRequest request) {
        StringBuilder result = new StringBuilder();
        Enumeration<String> names = request.getHeaderNames();

        while (names.hasMoreElements()) {
            String name = names.nextElement();
            result.append("\n    ").append(name).append(": ")
                    .append(value(name, request.getHeader(name)));
        }

        return result.isEmpty() ? "\n    (없음)" : result.toString();
    }

    /**
     * 응답 헤더 정리
     */
    private String headers(HttpServletResponse response) {
        StringBuilder result = new StringBuilder();

        for (String name : response.getHeaderNames()) {
            result.append("\n    ").append(name).append(": ")
                    .append(value(name, response.getHeader(name)));
        }

        return result.isEmpty() ? "\n    (없음)" : result.toString();
    }

    /**
     * 요청 파라미터 정리
     */
    private String parameters(HttpServletRequest request) {
        StringBuilder result = new StringBuilder();
        request.getParameterMap().forEach((name, values) -> result.append("\n    ").append(name)
                .append(": ").append(value(name, String.join(", ", Arrays.copyOf(values, Math.min(values.length, 3))))));
        return result.isEmpty() ? "\n    (없음)" : result.toString();
    }

    /**
     * 민감값 제거
     */
    private String value(String name, String raw) {
        String lower = name.toLowerCase(Locale.ROOT);

        if (lower.contains("authorization") || lower.contains("cookie") || lower.contains("password")
                || lower.contains("token") || lower.contains("secret") || lower.contains("credential")
                || lower.contains("api-key") || lower.contains("apikey") || lower.contains("code")
                || lower.equals("referer") || lower.equals("location")) {
            return "[REDACTED]";
        }

        if (raw == null) {
            return "";
        }

        String safe = raw.replace('\r', ' ').replace('\n', ' ');
        return safe.length() > 200 ? safe.substring(0, 200) + "…" : safe;
    }
}
