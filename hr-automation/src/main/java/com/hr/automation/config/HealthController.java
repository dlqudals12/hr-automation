package com.hr.automation.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 컨테이너 기동 상태를 확인하는 내부 HTTP 엔드포인트다.
 */
@RestController
public class HealthController {

    /**
     * Spring 애플리케이션이 요청을 받을 수 있으면 정상 응답한다.
     */
    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}
