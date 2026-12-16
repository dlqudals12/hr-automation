package com.hr.core.global.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 조회 결과가 있는 API에만 data를 담는다.
 */
@Getter
@Schema(description = "성공 API 응답")
public class SuccessResponse<T> extends CommonResponse {

    @Schema(description = "조회 결과. 변경 API에서는 null이다.")
    private final T data;

    /**
     * 성공 응답 생성
     */
    private SuccessResponse(T data) {
        super(ResponseCode.OK.getStatus(), ResponseCode.OK.name(), ResponseCode.OK.getMessage());
        this.data = data;
    }

    /**
     * 데이터 성공 응답 생성
     */
    public static <T> SuccessResponse<T> of(T data) {
        return new SuccessResponse<>(data);
    }

    /**
     * 빈 성공 응답 생성
     */
    public static SuccessResponse<Void> ok() {
        return new SuccessResponse<>(null);
    }
}
