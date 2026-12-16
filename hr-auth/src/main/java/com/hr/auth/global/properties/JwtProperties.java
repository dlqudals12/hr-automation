package com.hr.auth.global.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 서명 키와 만료 시간을 환경변수에서 바인딩한다.
 */
@ConfigurationProperties(prefix = "hr.jwt")
@Getter
@Setter
public class JwtProperties {

    private String secretBase64;
    private long accessMinutes = 60;
    private long refreshMinutes = 10080;
}
