package com.hr.auth.config.security.jwt;

import com.hr.auth.global.properties.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import javax.crypto.SecretKey;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtProperties jwtProperties;

    /**
     * 로그인 ID가 담긴 단기 토큰을 발급한다.
     */
    public String issue(String userId) {
        Instant now = Instant.now();
        return Jwts.builder().subject(userId).issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(jwtProperties.getExpirationMinutes() * 60)))
                .signWith(key()).compact();
    }

    /**
     * 검증된 토큰에서 로그인 ID를 반환한다.
     */
    public String subject(String token) {
        return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload().getSubject();
    }

    /**
     * 환경변수로 전달된 비밀키를 확인한다.
     */
    private SecretKey key() {
        byte[] bytes = Base64.getDecoder().decode(jwtProperties.getSecretBase64());
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET_BASE64 must contain at least 32 bytes");
        }
        return Keys.hmacShaKeyFor(bytes);
    }
}
