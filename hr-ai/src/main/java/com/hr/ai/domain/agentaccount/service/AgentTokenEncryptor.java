package com.hr.ai.domain.agentaccount.service;

import com.hr.ai.global.properties.AgentAccountProperties;
import com.hr.core.global.exception.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * DB에 저장하는 Agent 인증 토큰을 AES-GCM으로 암호화한다.
 */
@Component
@RequiredArgsConstructor
public class AgentTokenEncryptor {

    private final AgentAccountProperties agentAccountProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * 인증 토큰 암호화
     */
    public String encrypt(String plainText) {
        // 설정 키가 없으면 인증 토큰을 평문으로 저장하지 않는다.
        String keyBase64 = agentAccountProperties.getTokenKeyBase64();

        if (keyBase64 == null || keyBase64.isBlank()) {
            throw new ServiceUnavailableException("Agent 토큰 암호화 키가 없음");
        }

        try {
            // 등록한 AES 키의 길이를 암호화 전에 검증한다.
            byte[] key = Base64.getDecoder().decode(keyBase64);

            if (key.length != 16 && key.length != 24 && key.length != 32) {
                throw new IllegalArgumentException("AES key length");
            }

            // 같은 토큰도 저장할 때마다 다른 암호문이 되도록 IV를 만든다.
            byte[] iv = new byte[12];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // 복호화에 필요한 IV만 암호문 앞에 함께 저장한다.
            byte[] payload = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, payload, 0, iv.length);
            System.arraycopy(encrypted, 0, payload, iv.length, encrypted.length);

            return "enc:v1:" + Base64.getEncoder().encodeToString(payload);
        } catch (Exception exception) {
            throw new ServiceUnavailableException("Agent 토큰 암호화 실패");
        }
    }

    /**
     * 저장된 접근 토큰 복호화
     */
    public String decrypt(String encryptedText) {
        String keyBase64 = agentAccountProperties.getTokenKeyBase64();

        if (keyBase64 == null || keyBase64.isBlank() || encryptedText == null
                || !encryptedText.startsWith("enc:v1:")) {
            throw new ServiceUnavailableException("Agent 토큰 복호화 불가");
        }

        try {
            byte[] key = Base64.getDecoder().decode(keyBase64);
            byte[] payload = Base64.getDecoder().decode(encryptedText.substring("enc:v1:".length()));

            if ((key.length != 16 && key.length != 24 && key.length != 32) || payload.length <= 12) {
                throw new IllegalArgumentException("Invalid encrypted token");
            }

            byte[] iv = new byte[12];
            byte[] ciphertext = new byte[payload.length - iv.length];
            System.arraycopy(payload, 0, iv, 0, iv.length);
            System.arraycopy(payload, iv.length, ciphertext, 0, ciphertext.length);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new ServiceUnavailableException("Agent 토큰 복호화 실패");
        }
    }
}
