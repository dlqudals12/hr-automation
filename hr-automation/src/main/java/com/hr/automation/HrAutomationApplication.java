package com.hr.automation;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.SpringApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.hr")
@EntityScan("com.hr.core.data.model.entity")
@EnableJpaRepositories("com.hr")
@ConfigurationPropertiesScan("com.hr")
@EnableScheduling
public class HrAutomationApplication {

    /**
     * 애플리케이션 시작
     */
    public static void main(String[] args) {
        SpringApplication.run(HrAutomationApplication.class, args);
    }
}
