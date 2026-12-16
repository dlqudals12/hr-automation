package com.hr.customer.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 프로젝트 Git clone 작업의 로컬 경로와 실행 제한을 관리한다.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "hr.git")
public class GitProperties {

    private String projectRoot = "C:/hr-automation-git";
    private String command = "git";
    private long cloneTimeoutSeconds = 180;
}
