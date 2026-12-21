package com.hr.core.global.contract;

/**
 * 첨부가 연결된 업무 데이터에 따라 다운로드 접근 여부를 확인한다.
 */
public interface FileDownloadAccess {

    /**
     * 파일의 업무 연결 여부 확인
     */
    boolean isAttached(Long fileId);

    /**
     * 업무 첨부 다운로드 권한 확인
     */
    boolean canDownload(Long fileId, String loginId);
}
