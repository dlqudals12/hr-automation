package com.hr.ai.domain.agentaccount.processor;

import com.hr.ai.domain.agentaccount.dto.AgentAuthSnapshot;
import com.hr.ai.domain.agentaccount.dto.AgentCategoryDto;
import com.hr.ai.domain.agentaccount.dto.AgentDeviceCode;
import com.hr.ai.domain.agentaccount.dto.AgentUsageSnapshot;
import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.core.data.model.entity.agent.AgentType;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Agent별 계정 인증을 시작하고 저장된 결과를 확인한다.
 */
public interface AgentProcessor {

    AgentType agentType();

    AgentDeviceCode start(Path accountHome);

    AgentAuthSnapshot inspect(Path accountHome, LocalDateTime authStartedAt);

    AgentUsageSnapshot usage(Path accountHome, String accountId);

    AgentResponse<Long> inquiryCategoryAnalysis(
            String accessToken, Long projectId, String sessionId, String workDirectory, List<AgentCategoryDto> categories, String title, String contents, String addContents);

    AgentResponse<InquiryAnalysisResponse> inquiryAnalysis(
            String accessToken, Long inquiryId, String sessionId, String workDirectory, String title, String contents, String addContents);

    void release(Path accountHome);

    void cancel(Path accountHome);
}
