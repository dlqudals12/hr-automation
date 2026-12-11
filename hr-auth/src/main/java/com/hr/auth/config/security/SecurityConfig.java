package com.hr.auth.config.security;

import com.hr.auth.config.security.jwt.JwtService;
import com.hr.auth.config.security.jwt.JwtFilter;
import com.hr.auth.data.repository.user.UserRepository;
import com.hr.core.global.response.CommonResponse;
import com.hr.core.global.response.ResponseCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfig {

    /**
     * 비밀번호 해시 구현을 등록한다.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * API 권한과 무상태 인증을 설정한다.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService,
                                                   UserRepository userRepository, ObjectMapper objectMapper) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) -> {
                            ResponseCode code = ResponseCode.UNAUTHORIZED;
                            response.setStatus(code.getStatus());
                            response.setContentType("application/json;charset=UTF-8");
                            objectMapper.writeValue(response.getWriter(), new CommonResponse(code.getStatus(), code.name(), code.getMessage()));
                        })
                        .accessDeniedHandler((request, response, exception) -> {
                            ResponseCode code = ResponseCode.FORBIDDEN;
                            response.setStatus(code.getStatus());
                            response.setContentType("application/json;charset=UTF-8");
                            objectMapper.writeValue(response.getWriter(), new CommonResponse(code.getStatus(), code.name(), code.getMessage()));
                        }))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/login", "/health",
                                "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        // URL은 인증만 확인하고 역할별 접근은 Controller의 @Secured에서 결정한다.
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtFilter(jwtService, userRepository), UsernamePasswordAuthenticationFilter.class)
                .build();
    }

}
