package com.hr.ai.global.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


/**
 * 계정 홈과 인증 확인 작업의 서버 설정을 관리한다.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "hr.ai.agent-account")
public class AgentAccountProperties {

    private String storageDir = "./hr-ai/src/main/resources/codex-data";
    private String codexCommand = "codex";
    private String analysisWorkDir = ".";
    private long analysisTimeoutSeconds = 600;
    private String tokenKeyBase64;
}
