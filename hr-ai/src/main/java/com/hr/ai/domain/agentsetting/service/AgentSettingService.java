package com.hr.ai.domain.agentsetting.service;

import com.hr.ai.domain.agentaccount.processor.AgentProcessorRegistry;
import com.hr.ai.domain.agentsetting.dto.response.AgentSettingResponse;
import com.hr.core.data.model.entity.agent.AgentType;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.model.entity.user.UserSetting;
import com.hr.core.data.repository.user.UserSettingRepository;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.core.global.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 서버에서 지원하는 Agent와 사용자의 기본 Agent 선택을 관리한다.
 */
@Service
@RequiredArgsConstructor
public class AgentSettingService {

    private final AgentProcessorRegistry agentProcessorRegistry;
    private final ActorDirectory actorDirectory;
    private final UserSettingRepository userSettingRepository;

    /**
     * AI Agent 설정 조회
     */
    @Transactional(readOnly = true)
    public AgentSettingResponse setting(String loginId) {
        // 인증된 사용자의 저장된 선택값을 조회한다.
        User user = actorDirectory.user(loginId);
        AgentType agentType = userSettingRepository.findByUser_Id(user.getId())
                .map(UserSetting::getAgentType)
                .orElse(null);

        // 등록된 실행 구현을 기준으로 선택 가능 여부를 제공한다.
        List<AgentSettingResponse.AgentOptionResponse> agents = Arrays.stream(AgentType.values())
                .map(type -> AgentSettingResponse.AgentOptionResponse.builder()
                        .agentType(type)
                        .description(type.getDescription())
                        .supported(agentProcessorRegistry.supports(type))
                        .build())
                .toList();

        return AgentSettingResponse.builder().agentType(agentType).agents(agents).build();
    }

    /**
     * 기본 Agent 저장
     */
    @Transactional
    public void update(AgentType agentType, String loginId) {

        // 실행할 수 있는 Agent만 기본값으로 저장한다.
        if (!agentProcessorRegistry.supports(agentType)) {
            throw new BadRequestException("현재 사용할 수 없는 AI Agent입니다.");
        }

        // 로그인 사용자의 설정에만 선택값을 반영한다.
        User user = actorDirectory.user(loginId);
        UserSetting userSetting = userSettingRepository.findByUser_Id(user.getId())
                .orElseGet(() -> UserSetting.builder().user(user).build());
        userSetting.changeAgentType(agentType);
        userSettingRepository.save(userSetting);
    }
}
