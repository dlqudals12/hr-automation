package com.hr.auth.data.repository.user;

import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import java.util.List;

/**
 * 사용자 목록의 선택적 검색 조건을 정의한다.
 */
public interface UserRepositoryCustom {

    List<User> search(String loginId, String userName, Long teamId, Long groupId, Role roleType, Boolean useYn);
}
