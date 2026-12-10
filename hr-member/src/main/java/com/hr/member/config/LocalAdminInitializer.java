package com.hr.member.config;

import com.hr.member.global.properties.LocalAdminProperties;
import com.hr.core.data.model.entity.member.Role;
import com.hr.core.data.model.entity.member.User;
import com.hr.member.data.repository.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("local")
public class LocalAdminInitializer {

    /**
     * 로컬 프로필에서 명시적으로 요청된 관리자만 생성한다.
     */
    @Bean
    public CommandLineRunner localAdmin(UserRepository users, PasswordEncoder encoder, LocalAdminProperties properties) {
        return args -> {
            if (!properties.isEnabled()) {
                return;
            }

            if (properties.getUserId() == null || properties.getPassword() == null || properties.getPassword().length() < 12
                    || properties.getEmail() == null || properties.getUserName() == null) {
                throw new IllegalStateException("Local admin requires ID, 12+ character password, email and name");
            }

            if (!users.existsByUserId(properties.getUserId())) {
                User admin = User.builder()
                        .userId(properties.getUserId())
                        .password(encoder.encode(properties.getPassword()))
                        .email(properties.getEmail())
                        .userName(properties.getUserName())
                        .role(Role.ADMIN)
                        .build();
                users.save(admin);
            }
        };
    }
}
