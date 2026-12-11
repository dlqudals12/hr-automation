package com.hr.core.global.contract;

/**
 * 업무 모듈에서 로그인 사용자을 확인하는 경계다.
 */
public interface ActorDirectory {
    Long userId(String loginId);
    Long teamId(String loginId);
    Long teamIdByUserId(Long userId);
    boolean teamExists(Long teamId);
    boolean isAdmin(String loginId);
}
