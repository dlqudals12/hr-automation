package com.hr.automation.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 프런트 개발 서버의 API 접근에 필요한 CORS만 설정한다.
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final WebProperties webProperties;
    private final HttpAccessLogInterceptor httpAccessLogInterceptor;

    /**
     * API 요청·응답 로그 등록
     */
    @Override
    public void addInterceptors(InterceptorRegistry interceptorRegistry) {
        // 업무 API의 처리 흐름만 로그에 남긴다.
        interceptorRegistry.addInterceptor(httpAccessLogInterceptor)
                .addPathPatterns("/api/**");
    }

    /**
     * CORS 경로 설정
     */
    @Override
    public void addCorsMappings(CorsRegistry corsRegistry) {
        // 브라우저의 인증 헤더 사전 요청을 허용한다.
        corsRegistry.addMapping("/api/**")
                .allowedOrigins(webProperties.getAllowedOrigins().toArray(String[]::new))
                .allowCredentials(true)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type");
    }
}
