package com.hr.core.data.repository.user;

import com.hr.core.data.model.entity.user.UserSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 사용자 PK로 개인 화면·AI 기본 설정을 찾는 저장소다.
 */
public interface UserSettingRepository extends JpaRepository<UserSetting, Long> {
    Optional<UserSetting> findByUser_Id(Long userId);
}
