package com.hr.automation.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 컨테이너 기동 상태를 확인하는 내부 HTTP 엔드포인트다.
 */
@RestController
public class HealthController {

    /**
     * 상태 확인
     */
    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}
