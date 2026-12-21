package com.hr.ai.domain.agentaccount.service;

import com.hr.ai.domain.agentaccount.dto.AgentAccountTarget;
import com.hr.ai.domain.agentaccount.dto.AgentAuthSnapshot;
import com.hr.ai.domain.agentaccount.dto.AgentDeviceCode;
import com.hr.ai.domain.agentaccount.dto.AgentUsageSnapshot;
import com.hr.ai.domain.agentaccount.dto.response.AgentAccountResponse;
import com.hr.ai.domain.agentaccount.dto.response.AgentDeviceAuthResponse;
import com.hr.ai.domain.agentaccount.processor.AgentProcessor;
import com.hr.ai.domain.agentaccount.processor.AgentProcessorRegistry;
import com.hr.core.data.model.entity.agent.AgentAuthStatus;
import com.hr.core.global.exception.ConflictException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

/**
 * 계정별 Device Code 인증과 DB 인증 상태를 연결한다.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AgentAccountAuthService {

    private final AgentAccountService agentAccountService;
    private final AgentProcessorRegistry agentProcessorRegistry;
    private final AgentAccountPathService agentAccountPathService;

    /**
     * Device Code 인증 시작
     */
    public AgentDeviceAuthResponse start(Long accountId, String loginId) {
        // 인증 상태를 먼저 커밋해 화면이 진행 중임을 알게 한다.
        AgentAccountTarget target = agentAccountService.begin(accountId, loginId);
        AgentProcessor processor = agentProcessorRegistry.processor(target.getAgentType());
        Path accountHome = agentAccountPathService.accountHome(target.getAccountPath());

        try {
            // 장시간 대기하는 CLI는 DB 트랜잭션 밖에서 시작한다.
            AgentDeviceCode deviceCode = processor.start(accountHome);
            return AgentDeviceAuthResponse.from(deviceCode);
        } catch (RuntimeException exception) {
            // 시작 자체가 실패했으면 대기 상태를 남기지 않는다.
            agentAccountService.fail(accountId);
            throw exception;
        }
    }

    /**
     * 인증 상태 조회
     */
    public AgentAccountResponse status(Long accountId, String loginId) {
        // SSE 누락 시에도 본인 계정의 현재 DB 상태를 조회할 수 있다.
        return agentAccountService.authStatus(accountId, loginId);
    }

    /**
     * Device Code 인증 취소
     */
    public void cancel(Long accountId, String loginId) {
        // 본인 계정의 실행 중인 CLI만 종료한다.
        AgentAccountTarget target = agentAccountService.target(accountId, loginId);
        Path accountHome = agentAccountPathService.accountHome(target.getAccountPath());
        agentProcessorRegistry.processor(target.getAgentType()).cancel(accountHome);

        // 취소 뒤 늦게 들어온 완료 확인 요청이 상태를 바꾸지 못하게 한다.
        agentAccountService.cancel(accountId, loginId);
    }

    /**
     * 인증 완료 확인
     */
    public void complete(Long accountId, String loginId) {
        // 본인 계정의 진행 중인 인증만 완료 확인을 허용한다.
        AgentAccountTarget target = agentAccountService.target(accountId, loginId);

        if (target.getAuthStatus() != AgentAuthStatus.AUTHENTICATING) {
            throw new ConflictException("진행 중인 인증 없음");
        }

        AgentProcessor processor = agentProcessorRegistry.processor(target.getAgentType());
        Path accountHome = agentAccountPathService.accountHome(target.getAccountPath());

        // Codex가 이번 인증 파일을 저장하고 읽을 수 있을 때만 결과를 반영한다.
        AgentAuthSnapshot snapshot = processor.inspect(accountHome, target.getAuthCheckedAt());

        if (snapshot == null) {
            throw new ConflictException("Codex 인증 결과를 아직 확인할 수 없음");
        }

        // 저장 성공 후 인증 프로세스 참조만 해제한다.
        agentAccountService.complete(target.getId(), snapshot);
        processor.release(accountHome);

        // 사용량 조회 실패는 이미 완료된 계정 인증과 분리한다.
        try {
            AgentUsageSnapshot usage = processor.usage(accountHome, snapshot.getAccountId());
            agentAccountService.recordUsage(target.getId(), usage);
        } catch (RuntimeException exception) {
            log.warn("Agent 사용량 조회 실패: accountId={}, errorType={}",
                    target.getId(), exception.getClass().getSimpleName());
        }
    }
}
