package com.hr.automation;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.SpringApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.hr")
@EntityScan("com.hr.core.data.model.entity")
@EnableJpaRepositories("com.hr")
@ConfigurationPropertiesScan("com.hr")
public class HrAutomationApplication {

    /**
     * 플랫폼 서버를 시작한다.
     */
    public static void main(String[] args) {
        SpringApplication.run(HrAutomationApplication.class, args);
    }
}
