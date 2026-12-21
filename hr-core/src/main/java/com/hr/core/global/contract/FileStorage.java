package com.hr.core.global.contract;

import com.hr.core.data.model.entity.file.StoredFile;

import java.io.InputStream;
import java.nio.file.Path;

/**
 * 업무 모듈에서 원본과 메타데이터를 함께 저장하는 계약이다.
 */
public interface FileStorage {

    /**
     * 공통 파일 저장
     *
     * @param content 저장 후 구현체가 닫는 원본 스트림
     */
    StoredFile store(String originalFileName, String contentType, InputStream content, String loginId);

    /**
     * 업무 모듈이 접근 범위를 확인한 원본 경로 조회
     */
    Path originalPath(StoredFile file);
}
