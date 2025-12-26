package com.example.bankcards.util.encryption;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class CardEncryptor {

    @Value("${bank.card.encryption.algorithm:AES/CBC/PKCS5Padding}")
    private String algorithm;

    @Value("${bank.card.encryption.key}")
    private String secretKey;

    @Value("${bank.card.encryption.iv}")
    private String iv;

    @Value("${bank.card.encryption.hash-algorithm:SHA-256}")
    private String hashAlgorithm;

    public String encrypt(String data) {
        try {
            validateEncryptionConfig();

            Cipher cipher = Cipher.getInstance(algorithm);
            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8));

            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            String result = Base64.getEncoder().encodeToString(encrypted);

            log.debug("Data encrypted successfully. Original length: {}, Encrypted length: {}",
                data.length(), result.length());

            return result;
        } catch (Exception e) {
            log.error("Error encrypting data: {}", e.getMessage(), e);
            throw new RuntimeException("Error encrypting data", e);
        }
    }

    public String decrypt(String encryptedData) {
        try {
            validateEncryptionConfig();

            Cipher cipher = Cipher.getInstance(algorithm);
            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8));

            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            byte[] decoded = Base64.getDecoder().decode(encryptedData);
            byte[] decrypted = cipher.doFinal(decoded);
            String result = new String(decrypted, StandardCharsets.UTF_8);

            log.debug("Data decrypted successfully. Encrypted length: {}, Decrypted length: {}",
                encryptedData.length(), result.length());

            return result;
        } catch (Exception e) {
            log.error("Error decrypting data: {}", e.getMessage(), e);
            throw new RuntimeException("Error decrypting data", e);
        }
    }

    private void validateEncryptionConfig() {
        if (secretKey == null || secretKey.length() != 32) {
            throw new IllegalStateException(
                "Encryption key must be 32 characters long. Current length: " +
                (secretKey == null ? "null" : secretKey.length())
            );
        }

        if (iv == null || iv.length() != 16) {
            throw new IllegalStateException(
                "IV must be 16 characters long. Current length: " +
                (iv == null ? "null" : iv.length())
            );
        }

        log.debug("Encryption config validated. Algorithm: {}, Key length: {}, IV length: {}",
            algorithm, secretKey.length(), iv.length());
    }
}
