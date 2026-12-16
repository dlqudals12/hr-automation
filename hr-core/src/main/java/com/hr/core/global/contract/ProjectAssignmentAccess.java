package com.hr.core.global.contract;

import com.hr.core.data.model.entity.user.User;

/**
 * 프로젝트 모듈이 내부 담당 그룹과 사용자의 소속을 확인하는 계약이다.
 */
public interface ProjectAssignmentAccess {

    /**
     * 활성 그룹과 해당 그룹 소속의 활성 사용자인지 검증한다.
     */
    User validateProjectAssignee(Long groupId, Long userId);
}
