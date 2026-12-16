package com.hr.core.global.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 모든 API의 처리 결과 코드와 안내 문구를 전달한다.
 */
@Getter
@Schema(description = "공통 API 응답")
public class CommonResponse {

    @Schema(description = "HTTP 상태 코드")
    private final int status;

    @Schema(description = "업무 응답 코드")
    private final String code;

    @Schema(description = "처리 결과 안내 문구")
    private final String message;

    /**
     * 공통 응답 생성
     */
    public CommonResponse(int status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}
