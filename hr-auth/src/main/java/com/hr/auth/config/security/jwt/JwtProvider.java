package com.hr.auth.config.security.jwt;

import com.hr.auth.global.properties.JwtProperties;
import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;

/**
 * Access·Refresh JWT를 발급하고 서명·용도를 검증한다.
 */
@Component
public class JwtProvider {

    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;

    public record JwtTokenDto(String token, JwtTokenType tokenType, long expire) {
    }

    /**
     * JWT 서명 키 준비
     */
    public JwtProvider(JwtProperties jwtProperties) {
        // 서명 키는 발급·검증에 동일하게 사용한다.
        this.jwtProperties = jwtProperties;
        byte[] keyBytes = Base64.getDecoder().decode(jwtProperties.getSecretBase64());

        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET_BASE64 must contain at least 32 bytes");
        }

        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * JWT 발급
     */
    public JwtTokenDto generate(User user, JwtTokenType tokenType) {
        // 토큰 용도마다 별도 만료 시각을 부여한다.
        Instant now = Instant.now();
        long minutes = tokenType == JwtTokenType.ACCESS
                ? jwtProperties.getAccessMinutes() : jwtProperties.getRefreshMinutes();

        String token = Jwts.builder()
                .subject(user.getLoginId())
                .claim("id", user.getId().toString())
                .claim("userName", user.getUserName())
                .claim("role", user.getRoleType().name())
                .claim("tokenType", tokenType.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(minutes * 60)))
                .signWith(secretKey)
                .compact();

        return new JwtTokenDto(token, tokenType, minutes * 60);
    }

    /**
     * 요청 쿠키에서 JWT 조회
     */
    public String getToken(HttpServletRequest request, JwtTokenType tokenType) {
        // Access와 Refresh를 쿠키 이름으로 구분한다.
        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        return Arrays.stream(cookies)
                .filter(cookie -> cookie.getName().equals(tokenType.getCookieName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }

    /**
     * JWT 사용자 식별자 조회
     */
    public String subject(String token, JwtTokenType tokenType) {
        return claims(token, tokenType).getSubject();
    }

    /**
     * Access JWT 인증 정보 조회
     */
    public Authentication authentication(String token) {
        // 검증된 권한만 Controller의 @Secured 판단에 전달한다.
        Claims claims = claims(token, JwtTokenType.ACCESS);
        String role = claims.get("role", String.class);

        if (role == null || (!role.equals("USER") && !role.equals("ADMIN"))) {
            throw new JwtException("JWT role invalid");
        }

        // 사용자 식별 정보와 권한을 SecurityContext의 principal로 전달한다.
        CustomUserDetails customUserDetails = new CustomUserDetails(Long.valueOf(claims.get("id", String.class)),
                claims.getSubject(), claims.get("userName", String.class), Role.valueOf(role));

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                customUserDetails.getLoginId(), null, customUserDetails.getAuthorities());
        authentication.setDetails(customUserDetails);
        return authentication;
    }

    /**
     * JWT 서명과 용도 확인
     */
    private Claims claims(String token, JwtTokenType tokenType) {
        // 만료·서명 오류는 호출 측에서 인증 실패로 처리한다.
        Claims claims = Jwts.parser().verifyWith(secretKey).build()
                .parseSignedClaims(token).getPayload();

        if (!tokenType.name().equals(claims.get("tokenType", String.class))
                || claims.getSubject() == null || claims.getSubject().isBlank()) {
            throw new JwtException("JWT type or subject invalid");
        }

        return claims;
    }
}
