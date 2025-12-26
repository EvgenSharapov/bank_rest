package com.example.bankcards.util.encryption;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@Slf4j
@Component
public class HashGenerator {

    @Value("${bank.card.encryption.hash-algorithm:SHA-256}")
    private String hashAlgorithm;

    public String generateHash(String data) {
        try {
            MessageDigest digest = MessageDigest.getInstance(hashAlgorithm);
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            String result = Base64.getEncoder().encodeToString(hash);

            log.debug("Hash generated for data of length: {}, Hash: {}", data.length(), result);

            return result;
        } catch (Exception e) {
            log.error("Error generating hash: {}", e.getMessage(), e);
            throw new RuntimeException("Error generating hash", e);
        }
    }

    //реализовать позже
    public String generateSecureKey() {
        java.security.SecureRandom random = new java.security.SecureRandom();
        byte[] key = new byte[32]; // 256 bits
        random.nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }

    //реализовать позже
    public String generateSecureIv() {
        java.security.SecureRandom random = new java.security.SecureRandom();
        byte[] ivBytes = new byte[16]; // 128 bits
        random.nextBytes(ivBytes);
        return Base64.getEncoder().encodeToString(ivBytes);
    }
}
