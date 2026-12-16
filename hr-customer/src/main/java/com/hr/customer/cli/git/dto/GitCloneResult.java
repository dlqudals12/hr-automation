package com.hr.customer.cli.git.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 로컬 Git clone 수행 결과를 전달한다.
 */
@Getter
@Builder
public class GitCloneResult {

    private Boolean success;
    private Integer exitCode;
    private String branch;
    private String commitHash;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
