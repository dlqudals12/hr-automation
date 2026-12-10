package com.hr.file.global.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 로컬 파일 저장소의 루트 경로를 설정에서 바인딩한다.
 */
@ConfigurationProperties(prefix = "hr.file")
@Getter
@Setter
public class FileProperties {

    private String storageDir;
}
