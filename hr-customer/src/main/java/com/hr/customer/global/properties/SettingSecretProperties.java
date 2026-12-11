package com.hr.customer.global.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 프로젝트 비밀 설정값의 암호화 키를 환경변수에서 받는다.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "hr.setting-secret")
public class SettingSecretProperties {

    private String keyBase64;
}
