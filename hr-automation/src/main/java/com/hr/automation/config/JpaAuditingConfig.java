package com.hr.automation.config;

import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.global.util.AuthUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

/**
 * JPA 엔티티의 등록 및 수정 감사 처리를 설정한다.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "jpaAuditorAware")
public class JpaAuditingConfig {

    /**
     * 공통 감사 사용자 설정
     */
    @Bean
    public AuditorAware<String> jpaAuditorAware() {
        // 감사 이벤트가 발생한 시점의 로그인 ID를 사용하고 시스템 작업에는 기본값을 남긴다.
        return () -> Optional.ofNullable(AuthUtil.auth())
                .map(CustomUserDetails::getLoginId)
                .or(() -> Optional.of("system"));
    }
}
