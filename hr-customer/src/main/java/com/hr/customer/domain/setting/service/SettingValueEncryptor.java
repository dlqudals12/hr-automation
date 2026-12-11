package com.hr.customer.domain.setting.service;

import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.response.ResponseCode;
import com.hr.customer.global.properties.SettingSecretProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 프로젝트 비밀 설정값을 AES-GCM으로 암호화해 저장한다.
 */
@Component
@RequiredArgsConstructor
public class SettingValueEncryptor {

    private final SettingSecretProperties settingSecretProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * 암호화 키가 준비된 경우에만 비밀값을 저장 가능한 문자열로 변환한다.
     */
    public String encrypt(String plainText) {
        // 비밀키는 설정에서만 읽고 값과 함께 저장하지 않는다.
        String keyBase64 = settingSecretProperties.getKeyBase64();

        // 키가 없을 때 평문 저장으로 우회하지 않는다.
        if (keyBase64 == null || keyBase64.isBlank()) {
            throw new BusinessException(ResponseCode.SERVICE_UNAVAILABLE, "설정값 암호화 키가 없음");
        }

        try {
            // 설정된 Base64 키를 AES 키 바이트로 변환한다.
            byte[] key = Base64.getDecoder().decode(keyBase64);

            // AES에서 허용하지 않는 키 길이는 암호화 전에 거부한다.
            if (key.length != 16 && key.length != 24 && key.length != 32) {
                throw new IllegalArgumentException("AES key length");
            }

            // 같은 평문도 요청마다 다른 암호문이 되도록 IV를 새로 만든다.
            byte[] iv = new byte[12];
            secureRandom.nextBytes(iv);

            // 인증 태그가 포함되는 GCM으로 비밀값을 암호화한다.
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // 복호화에 필요한 IV를 암호문 앞에 붙여 저장한다.
            byte[] payload = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, payload, 0, iv.length);
            System.arraycopy(encrypted, 0, payload, iv.length, encrypted.length);

            return "enc:v1:" + Base64.getEncoder().encodeToString(payload);
        } catch (Exception exception) {
            // 키나 암호화 설정이 잘못돼도 비밀 원문은 오류 메시지에 포함하지 않는다.
            throw new BusinessException(ResponseCode.SERVICE_UNAVAILABLE, "설정값 암호화 실패");
        }
    }
}
