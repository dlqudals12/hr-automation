package com.hr.ai.domain.session.dto;

import lombok.Builder;
import lombok.Value;

/**
 * 커밋된 대화 결과의 발송 대상, 실행 계정, SSE 본문을 전달한다.
 */
@Value
@Builder
public class AgentChatCompletion {

    String loginId;
    Long accountId;
    Contents contents;

    /**
     * 대화 요청자가 완료된 답변을 조회할 때 사용하는 정보다.
     */
    @Value
    @Builder
    public static class Contents {

        String inquiryId;
        String sessionId;
        String executionId;
        String questionMessageId;
        String answerMessageId;
        String status;
    }
}
