package com.hr.auth.domain.user.dto.response;

import com.hr.core.data.model.entity.user.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

/**
 * 담당자 선택에 필요한 사용자 식별자와 이름이다.
 */
@Getter
@Builder
@Schema(description = "사용자 선택 응답")
public class UserOptionResponse {

    @Schema(description = "사용자 ID")
    private final String id;

    @Schema(description = "사용자명")
    private final String userName;

    /**
     * 사용자 선택 응답 변환
     */
    public static UserOptionResponse from(User user) {
        return UserOptionResponse.builder()
                .id(user.getId().toString())
                .userName(user.getUserName())
                .build();
    }
}
