package com.hr.file.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties("hr.file")
public record FileStorageProperties(Path storageDir) {
}
