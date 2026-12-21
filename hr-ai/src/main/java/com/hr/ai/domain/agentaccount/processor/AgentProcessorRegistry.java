package com.hr.ai.domain.agentaccount.processor;

import com.hr.core.data.model.entity.agent.AgentType;
import com.hr.core.global.exception.ServiceUnavailableException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Agent 유형에 맞는 계정 인증 구현체를 선택한다.
 */
@Component
public class AgentProcessorRegistry {

    private final Map<AgentType, AgentProcessor> processors = new EnumMap<>(AgentType.class);

    /**
     * 인증 구현체 등록
     */
    public AgentProcessorRegistry(List<AgentProcessor> processors) {
        // 같은 Agent 구현이 중복 등록되면 실행 대상을 임의로 선택하지 않는다.
        for (AgentProcessor processor : processors) {
            if (this.processors.putIfAbsent(processor.agentType(), processor) != null) {
                throw new IllegalStateException("Agent 인증 구현 중복: " + processor.agentType());
            }
        }
    }

    /**
     * 인증 구현체 조회
     */
    public AgentProcessor processor(AgentType agentType) {
        // 구현되지 않은 Agent 유형은 외부 실행 전에 거부한다.
        AgentProcessor processor = processors.get(agentType);

        if (processor == null) {
            throw new ServiceUnavailableException("지원하지 않는 Agent 인증 유형");
        }

        return processor;
    }

    /**
     * Agent 구현 지원 여부 확인
     */
    public boolean supports(AgentType agentType) {
        return processors.containsKey(agentType);
    }
}
