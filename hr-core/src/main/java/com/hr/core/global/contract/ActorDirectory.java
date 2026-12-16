package com.hr.core.global.contract;

import com.hr.core.data.model.entity.user.User;

/**
 * 업무 모듈에서 활성 로그인 사용자를 조회하는 경계다.
 */
public interface ActorDirectory {
    User user(String loginId);
}
