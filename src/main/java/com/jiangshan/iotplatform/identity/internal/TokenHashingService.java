package com.jiangshan.iotplatform.identity.internal;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/** 生成不可预测令牌，并用不可逆 SHA-256 摘要作为数据库检索键。 */
@Component
class TokenHashingService {

    private final SecureRandom secureRandom = new SecureRandom();

    String newRefreshToken() {
        byte[] bytes = new byte[32]; // 256 位随机熵
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("JVM must support SHA-256", exception);
        }
    }
}
