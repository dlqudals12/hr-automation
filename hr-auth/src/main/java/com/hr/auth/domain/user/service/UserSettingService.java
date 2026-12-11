package com.hr.auth.domain.user.service;

import com.hr.core.data.model.entity.user.UserSetting;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.auth.data.repository.user.UserSettingRepository;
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
     * 토큰의 로그인 ID로만 개인 설정을 조회한다.
     */
    @Transactional(readOnly = true)
    public SettingResponse setting(String loginId) {
        // 요청 본문 대신 인증된 로그인 ID로 설정 소유자를 결정한다.
        Long userId = actorDirectory.userId(loginId);

        // 저장된 설정이 없으면 초기 화면 테마를 전달한다.
        return userSettingRepository.findByUserId(userId).map(SettingResponse::from)
                .orElse(new SettingResponse("LIGHT", null, null, null));
    }

    /**
     * 사용자 입력 PK 대신 토큰의 로그인 ID로 저장 대상을 결정한다.
     */
    @Transactional
    public void update(SettingRequest request, String loginId) {
        // 다른 사용자의 설정을 수정할 수 없도록 인증된 사용자를 기준으로 조회한다.
        Long userId = actorDirectory.userId(loginId);

        // 첫 저장이면 현재 사용자의 설정 행을 생성한다.
        UserSetting setting = userSettingRepository.findByUserId(userId)
                .orElseGet(() -> UserSetting.builder().userId(userId).build());

        // 입력된 화면·AI 기본값을 Entity에 적용한다.
        setting.update(request.getTheme(), request.getAgentType(), request.getModel(), request.getReasoningEffort());

        // 새 설정과 기존 설정 모두 같은 저장 경로를 사용한다.
        userSettingRepository.save(setting);
    }
}
