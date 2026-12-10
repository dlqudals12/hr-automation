package com.hr.member.global.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 로컬 프로필에서만 사용하는 관리자 초기화 설정이다.
 */
@ConfigurationProperties(prefix = "hr.local-admin")
@Getter
@Setter
public class LocalAdminProperties {

    private boolean enabled;
    private String userId;
    private String password;
    private String email;
    private String userName;
}
