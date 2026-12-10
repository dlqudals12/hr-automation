package com.hr.member.domain.user.service;

import com.hr.core.data.model.entity.member.UserSetting;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.member.data.repository.user.UserSettingRepository;
import com.hr.member.domain.user.dto.request.SettingRequest;
import com.hr.member.domain.user.dto.response.SettingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserSettingService {

    private final UserSettingRepository settings;
    private final ActorDirectory actors;

    /**
     * 토큰의 로그인 ID로만 개인 설정을 조회한다.
     */
    @Transactional(readOnly = true)
    public SettingResponse setting(String loginId) {
        Long userId = actors.userId(loginId);
        return settings.findByUserId(userId).map(SettingResponse::from)
                .orElse(new SettingResponse("LIGHT", null, null, null));
    }

    /**
     * 사용자 입력 PK 대신 토큰의 로그인 ID로 저장 대상을 결정한다.
     */
    @Transactional
    public SettingResponse update(SettingRequest request, String loginId) {
        Long userId = actors.userId(loginId);
        UserSetting setting = settings.findByUserId(userId)
                .orElseGet(() -> UserSetting.builder().userId(userId).build());
        setting.update(request.getTheme(), request.getAgentType(), request.getModel(), request.getReasoningEffort());
        return SettingResponse.from(settings.save(setting));
    }
}
