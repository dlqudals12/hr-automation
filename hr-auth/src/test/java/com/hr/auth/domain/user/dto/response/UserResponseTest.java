package com.hr.auth.domain.user.dto.response;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class UserResponseTest {
    /**
     * 브라우저 정밀도를 넘는 PK는 문자열이고 비밀번호는 노출되지 않는다.
     */
    @Test void bigintAndPassword() throws Exception {
        User user = User.builder().teamId(1L).loginId("tester").password("hashed-secret")
                .userName("테스터").email("t@example.local").roleType(Role.USER).build();
        ReflectionTestUtils.setField(user, "id", 9007199254740993L);
        UserResponse response = UserResponse.from(user);
        String json = new ObjectMapper().writeValueAsString(response);
        assertTrue(json.contains("\"id\":\"9007199254740993\""));
        assertFalse(json.contains("password"));
    }
}
