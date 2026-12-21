package com.hr.ai.domain.agentaccount.service;

import com.hr.core.data.repository.agentaccount.AgentAccountRepository;
import com.hr.ai.domain.agentaccount.dto.AgentAccountTarget;
import com.hr.ai.domain.agentaccount.dto.AgentAuthSnapshot;
import com.hr.ai.domain.agentaccount.dto.AgentUsageSnapshot;
import com.hr.ai.domain.agentaccount.dto.request.AgentAccountRequest;
import com.hr.ai.domain.agentaccount.dto.request.AgentAccountUpdateRequest;
import com.hr.ai.domain.agentaccount.dto.response.AgentAccountResponse;
import com.hr.ai.domain.agentaccount.processor.AgentProcessorRegistry;
import com.hr.ai.event.agent.AgentAccountAuthChangedEvent;
import com.hr.core.data.model.entity.agent.AgentAccount;
import com.hr.core.data.model.entity.agent.AgentAccountScope;
import com.hr.core.data.model.entity.agent.AgentAuthStatus;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.global.contract.ActorDirectory;
import com.hr.core.global.exception.ConflictException;
import com.hr.core.global.exception.DataNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.util.List;

/**
 * Agent 계정의 소유권과 인증 상태 변경을 관리한다.
 */
@Service
@RequiredArgsConstructor
public class AgentAccountService {

    private final AgentAccountRepository agentAccountRepository;
    private final AgentAccountPathService agentAccountPathService;
    private final AgentProcessorRegistry agentProcessorRegistry;
    private final AgentTokenEncryptor agentTokenEncryptor;
    private final ActorDirectory actorDirectory;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * 회사 공통 및 본인 개인 Agent 계정 목록 조회
     */
    @Transactional(readOnly = true)
    public List<AgentAccountResponse> accounts(String loginId) {
        // 개인 계정은 로그인 사용자의 소유 범위만 사용한다.
        Long userId = actorDirectory.user(loginId).getId();

        // 인증 비밀값과 서버 경로를 제외한 화면 응답으로 변환한다.
        return agentAccountRepository.findVisibleAccounts(userId)
                .stream().map(account -> AgentAccountResponse.from(account, userId)).toList();
    }

    /**
     * 회사 공통 또는 본인 개인 Agent 계정 조회
     */
    @Transactional(readOnly = true)
    public AgentAccountResponse account(Long accountId, String loginId) {
        // 목록 조건을 상세에도 적용해 다른 사용자의 개인 계정은 노출하지 않는다.
        Long userId = actorDirectory.user(loginId).getId();
        AgentAccount agentAccount = agentAccountRepository.findVisibleAccount(accountId, userId)
                .orElseThrow(DataNotFoundException::new);
        return AgentAccountResponse.from(agentAccount, userId);
    }

    /**
     * 본인 계정 인증 상태 조회
     */
    @Transactional(readOnly = true)
    public AgentAccountResponse authStatus(Long accountId, String loginId) {
        // 인증 흐름은 계정 소유자만 확인한다.
        AgentAccount agentAccount = owned(accountId, loginId);
        return AgentAccountResponse.from(agentAccount, agentAccount.getUser().getId());
    }

    /**
     * Agent 계정 등록
     */
    @Transactional
    public void register(AgentAccountRequest request, String loginId) {
        // 현재 연결 가능한 Agent 유형만 등록한다.
        agentProcessorRegistry.processor(request.getAgentType());

        // 폴더 소유자는 요청값이 아니라 인증된 사용자로 결정한다.
        User user = actorDirectory.user(loginId);
        Path accountHome = agentAccountPathService.create(user.getId());

        // 별도 인증이 완료되기 전에는 미인증 계정으로만 등록한다.
        AgentAccount agentAccount = AgentAccount.builder()
                .user(user)
                .agentType(request.getAgentType())
                .accountName(request.getAccountName())
                .accountScope(request.getAccountScope())
                .accountPath(accountHome.toString())
                .build();

        agentAccountRepository.save(agentAccount);
    }

    /**
     * Agent 계정 표시명과 사용 범위 수정
     */
    @Transactional
    public void update(AgentAccountUpdateRequest request, String loginId) {
        // 소유 계정에서만 사용자가 편집할 수 있는 필드를 바꾼다.
        AgentAccount agentAccount = owned(request.getId(), loginId);
        AgentAccountScope scope = request.getAccountScope() == null ? agentAccount.getAccountScope() : request.getAccountScope();

        agentAccount.update(request.getAccountName(), scope);
    }

    /**
     * Agent 계정 사용 여부 변경
     */
    @Transactional
    public void use(Long accountId, boolean useYn, String loginId) {
        // 인증 상태와 사용 여부는 별도로 관리한다.
        AgentAccount agentAccount = owned(accountId, loginId);
        agentAccount.changeUse(useYn);
    }

    /**
     * Agent 계정 삭제
     */
    @Transactional
    public void delete(Long accountId, String loginId) {
        // 인증 중인 계정은 프로세스 종료를 먼저 요청하게 한다.
        AgentAccount agentAccount = owned(accountId, loginId);

        if (agentAccount.getAuthStatus() == AgentAuthStatus.AUTHENTICATING) {
            throw new ConflictException("인증 진행 중인 계정");
        }

        // DB 참조 제약을 먼저 확인한 뒤 인증 파일을 지운다.
        agentAccountRepository.delete(agentAccount);
        agentAccountRepository.flush();
        agentAccountPathService.delete(agentAccount.getAccountPath());
    }

    /**
     * 인증 대상 조회
     */
    @Transactional(readOnly = true)
    public AgentAccountTarget target(Long accountId, String loginId) {
        // 요청 사용자의 계정 경로만 외부 인증 경계로 전달한다.
        return target(owned(accountId, loginId));
    }

    /**
     * 인증 시작 상태 저장
     */
    @Transactional
    public AgentAccountTarget begin(Long accountId, String loginId) {
        // 사용하지 않는 계정과 중복 인증 시작을 거부한다.
        AgentAccount agentAccount = owned(accountId, loginId);

        if (!agentAccount.getUseYn() || agentAccount.getAuthStatus() == AgentAuthStatus.AUTHENTICATING) {
            throw new ConflictException("Agent 계정 인증을 시작할 수 없음");
        }

        // 새 로그인 정보가 저장될 때까지 이전 토큰을 사용하지 않는다.
        agentAccount.startAuthentication();
        changed(agentAccount, loginId);

        return target(agentAccount);
    }

    /**
     * 인증 완료 저장
     */
    @Transactional
    public void complete(Long accountId, AgentAuthSnapshot snapshot) {
        // 취소와 완료 확인이 겹쳐도 취소한 계정의 인증을 되살리지 않는다.
        AgentAccount agentAccount = agentAccountRepository.findById(accountId)
                .orElseThrow(DataNotFoundException::new);

        if (agentAccount.getAuthStatus() != AgentAuthStatus.AUTHENTICATING) {
            return;
        }

        // 저장 전 두 토큰을 각각 암호화하고 원문을 이벤트에 넣지 않는다.
        String accessToken = agentTokenEncryptor.encrypt(snapshot.getAccessToken());
        String refreshToken = agentTokenEncryptor.encrypt(snapshot.getRefreshToken());
        agentAccount.completeAuthentication(snapshot.getEmail(), snapshot.getAuthType(), accessToken,
                snapshot.getAccessTokenAt(), refreshToken, snapshot.getRefreshTokenAt());

        // 커밋 후 소유자의 화면에 상태 변경을 알린다.
        changed(agentAccount, agentAccount.getUser().getLoginId());
    }

    /**
     * Agent 계정 사용량 저장
     */
    @Transactional
    public void recordUsage(Long accountId, AgentUsageSnapshot usage) {
        // 인증 완료 상태의 계정에만 조회된 사용량을 반영한다.
        AgentAccount agentAccount = agentAccountRepository.findLockedById(accountId)
                .orElseThrow(DataNotFoundException::new);

        if (agentAccount.getAuthStatus() != AgentAuthStatus.AUTHENTICATED) {
            return;
        }

        // 동시 실행이 더 오래된 사용량으로 최신 값을 덮지 않도록 한다.
        if (agentAccount.getUsageCheckedAt() != null && !usage.getCheckedAt().isAfter(agentAccount.getUsageCheckedAt())) {
            return;
        }

        // 사용률과 다음 초기화 시각은 한 번의 조회 결과로 함께 저장한다.
        agentAccount.recordUsage(usage.getPrimaryUsedPercent(), usage.getPrimaryResetAt(),
                usage.getSecondaryUsedPercent(), usage.getSecondaryResetAt(), usage.getCheckedAt());
    }

    /**
     * 인증 실패 저장
     */
    @Transactional
    public void fail(Long accountId) {
        // 취소 이후의 실패 이벤트가 현재 상태를 덮지 않게 한다.
        AgentAccount agentAccount = agentAccountRepository.findById(accountId)
                .orElseThrow(DataNotFoundException::new);

        if (agentAccount.getAuthStatus() != AgentAuthStatus.AUTHENTICATING) {
            return;
        }

        // 인증을 완료하지 못한 계정은 실행 후보에서 제외한다.
        agentAccount.changeAuthStatus(AgentAuthStatus.FAILED);
        changed(agentAccount, agentAccount.getUser().getLoginId());
    }

    /**
     * 인증 취소 저장
     */
    @Transactional
    public void cancel(Long accountId, String loginId) {
        // 인증 진행 중인 본인 계정만 미인증 상태로 돌린다.
        AgentAccount agentAccount = owned(accountId, loginId);

        if (agentAccount.getAuthStatus() != AgentAuthStatus.AUTHENTICATING) {
            throw new ConflictException("진행 중인 인증 없음");
        }

        agentAccount.clearAuthentication();
        changed(agentAccount, loginId);
    }

    /**
     * 본인 계정 Entity 조회
     */
    private AgentAccount owned(Long accountId, String loginId) {
        // 계정 소유권을 조회 조건에서 제한한다.
        Long userId = actorDirectory.user(loginId).getId();
        
        return agentAccountRepository.findByIdAndUser_Id(accountId, userId)
                .orElseThrow(DataNotFoundException::new);
    }

    /**
     * 인증 대상 변환
     */
    private AgentAccountTarget target(AgentAccount agentAccount) {
        return AgentAccountTarget.builder()
                .id(agentAccount.getId())
                .agentType(agentAccount.getAgentType())
                .accountPath(agentAccount.getAccountPath())
                .authStatus(agentAccount.getAuthStatus())
                .authCheckedAt(agentAccount.getAuthCheckedAt())
                .build();
    }

    /**
     * 인증 상태 이벤트 등록
     */
    private void changed(AgentAccount agentAccount, String loginId) {
        // 트랜잭션 커밋 후에만 SSE 리스너가 실행된다.
        applicationEventPublisher.publishEvent(new AgentAccountAuthChangedEvent(loginId,
                agentAccount.getId(), agentAccount.getAuthStatus().name()));
    }
}
