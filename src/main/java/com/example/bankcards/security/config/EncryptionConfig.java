package com.example.bankcards.security.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.security.crypto.keygen.StringKeyGenerator;

//@Configuration
//public class EncryptionConfig {
//
//    @Value("${bank.card.encryption.key:12345678901234567890123456789012}")
//    private String encryptionKey;
//
//    @Value("${bank.card.encryption.iv:1234567890123456}")
//    private String encryptionIv;
//
//    @Bean
//    public TextEncryptor textEncryptor() {
//        return Encryptors.text(encryptionKey, encryptionIv);
//    }
//
//    @Bean
//    public StringKeyGenerator keyGenerator() {
//        return KeyGenerators.string();
//    }
//}
