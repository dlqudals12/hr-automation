package com.hr.customer.domain.git.dto;

import lombok.Builder;
import lombok.Getter;

/**
 * clone 실행 전에 확정한 저장소 설정을 전달한다.
 */
@Getter
@Builder
public class GitCloneTarget {

    private Long gitRepositoryId;
    private String repositoryUrl;
    private String localPath;
    private String branch;
    private String environmentType;
}
