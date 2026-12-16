package com.hr.auth.domain.user.service;

import com.hr.core.data.model.entity.user.UserSetting;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.core.data.repository.user.UserSettingRepository;
import com.hr.auth.domain.user.dto.request.SettingRequest;
import com.hr.auth.domain.user.dto.response.SettingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 로그인 사용자 본인의 화면·AI 기본 설정을 관리한다.
 */
@Service
@RequiredArgsConstructor
public class UserSettingService {

    private final UserSettingRepository userSettingRepository;
    private final ActorDirectory actorDirectory;

    /**
     * 사용자 설정 조회
     */
    @Transactional(readOnly = true)
    public SettingResponse setting(String loginId) {
        // 요청 본문 대신 인증된 로그인 ID로 설정 소유자를 결정한다.
        User user = actorDirectory.user(loginId);
        Long userId = user.getId();

        // 저장된 설정이 없으면 초기 화면 테마를 전달한다.
        return userSettingRepository.findByUser_Id(userId).map(SettingResponse::from)
                .orElse(SettingResponse.builder().theme("LIGHT").build());
    }

    /**
     * 사용자 설정 수정
     */
    @Transactional
    public void update(SettingRequest request, String loginId) {
        // 다른 사용자의 설정을 수정할 수 없도록 인증된 사용자를 기준으로 조회한다.
        User user = actorDirectory.user(loginId);
        Long userId = user.getId();

        // 첫 저장이면 현재 사용자의 설정 행을 생성한다.
        UserSetting setting = userSettingRepository.findByUser_Id(userId)
                .orElseGet(() -> UserSetting.builder().user(user).build());

        // 입력된 화면·AI 기본값을 Entity에 적용한다.
        setting.update(request.getTheme(), request.getAgentType(), request.getModel(), request.getReasoningEffort());

        // 새 설정과 기존 설정 모두 같은 저장 경로를 사용한다.
        userSettingRepository.save(setting);
    }
}
