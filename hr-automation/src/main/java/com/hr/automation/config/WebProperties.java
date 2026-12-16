package com.hr.automation.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * 프런트 개발 서버에서 API를 호출할 수 있는 출처를 관리한다.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "hr.web")
public class WebProperties {

    private List<String> allowedOrigins = List.of();
}
