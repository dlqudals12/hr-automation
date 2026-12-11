package com.hr.auth.config;

import com.hr.auth.global.properties.LocalAdminProperties;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.Team;
import com.hr.core.data.model.entity.user.User;
import com.hr.auth.data.repository.team.TeamRepository;
import com.hr.auth.data.repository.user.UserRepository;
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
    public CommandLineRunner localAdmin(UserRepository users, TeamRepository teams, PasswordEncoder encoder,
                                        LocalAdminProperties properties) {
        return args -> {
            if (!properties.isEnabled()) {
                return;
            }

            if (properties.getUserId() == null || properties.getPassword() == null || properties.getPassword().length() < 12
                    || properties.getEmail() == null || properties.getUserName() == null) {
                throw new IllegalStateException("Local admin requires ID, 12+ character password, email and name");
            }

            if (!users.existsByLoginId(properties.getUserId())) {
                // 새 USER 스키마는 팀이 필수이므로 로컬 관리자용 팀을 준비한다.
                Team team = teams.findByTeamName("로컬 관리자")
                        .orElseGet(() -> teams.save(Team.builder().teamName("로컬 관리자").description("로컬 개발 관리자").build()));

                User admin = User.builder()
                        .teamId(team.getId())
                        .loginId(properties.getUserId())
                        .password(encoder.encode(properties.getPassword()))
                        .userName(properties.getUserName())
                        .email(properties.getEmail())
                        .roleType(Role.ADMIN)
                        .build();
                users.save(admin);
            }
        };
    }
}
