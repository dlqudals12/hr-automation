package com.hr.member.domain.user.dto.response;

import com.hr.member.domain.user.dto.response.UserResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.core.data.model.entity.member.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserResponseTest {
    /**
     * 브라우저 정밀도를 넘는 PK는 문자열이고 비밀번호는 노출되지 않는다.
     */
    @Test void bigintAndPassword() throws Exception {
        UserResponse response = new UserResponse("9007199254740993", null, "tester", "t@example.local", "테스터", Role.USER, true);
        String json = new ObjectMapper().writeValueAsString(response);
        assertTrue(json.contains("\"id\":\"9007199254740993\""));
        assertFalse(json.contains("password"));
    }
}
