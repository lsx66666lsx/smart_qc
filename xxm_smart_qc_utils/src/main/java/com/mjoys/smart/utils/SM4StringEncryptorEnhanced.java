package com.mjoys.smart.utils;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.jasypt.encryption.StringEncryptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Base64;

/**
 * @Title: SM4StringEncryptorEnhanced
 * @Author Yaojh
 * @Package com.mjoys.sharding.core.util
 * @Date 2025/9/18 14:45
 * @description: 增强版SM4字符串加密器 - 支持多种加密模式、更好的错误处理和性能优化
 */
@Slf4j
@Component("sm4EncryptorEnhanced")
public class SM4StringEncryptorEnhanced implements StringEncryptor {

    @Value("${sm4.encryptor.key:}")
    private String base64Key; // 从配置读取 Base64 编码的密钥

    /**
     * -- GETTER --
     *  获取当前加密模式
     */
    @Getter
    @Value("${sm4.encryptor.mode:CBC}")
    private String encryptionMode; // 加密模式：CBC

    @Value("${sm4.encryptor.fallback.enabled:true}")
    private boolean fallbackEnabled; // 是否启用降级模式

    private byte[] keyBytes;
    private boolean useCBCMode;

    @PostConstruct
    public void init() {
        validateConfiguration();
        initializeKey();
        initializeMode();

        log.info("SM4加密器初始化完成 - 模式: {}, 降级支持: {}", encryptionMode, fallbackEnabled);
    }

    /**
     * 验证配置参数
     */
    private void validateConfiguration() {
        if (base64Key == null || base64Key.trim().isEmpty()) {
            throw new IllegalStateException("SM4密钥未配置，请设置 sm4.encryptor.key 参数");
        }

        if (!"CBC".equalsIgnoreCase(encryptionMode) && !"ECB".equalsIgnoreCase(encryptionMode)) {
            log.warn("不支持的加密模式: {}，将使用默认CBC模式", encryptionMode);
            encryptionMode = "CBC";
        }
    }

    /**
     * 初始化密钥
     */
    private void initializeKey() {
        try {
            this.keyBytes = Base64.getDecoder().decode(base64Key.trim());

            if (!SM4EncryptorUtilEnhanced.validateKey(keyBytes)) {
                throw new IllegalStateException("SM4密钥格式错误，必须为16字节长度");
            }

            log.debug("SM4密钥初始化成功，长度: {} 字节", keyBytes.length);

        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("SM4密钥Base64解码失败: " + e.getMessage(), e);
        }
    }

    /**
     * 初始化加密模式
     */
    private void initializeMode() {
        this.useCBCMode = "CBC".equalsIgnoreCase(encryptionMode);
        log.debug("SM4加密模式设置为: {}", useCBCMode ? "CBC" : "ECB");
    }

    @Override
    public String encrypt(String plaintext) {
        if (plaintext == null) {
            return null;
        }

        if (plaintext.isEmpty()) {
            return "";
        }

        try {
            String result = useCBCMode ?
                SM4EncryptorUtilEnhanced.encryptCBC(plaintext, keyBytes) :
                SM4EncryptorUtilEnhanced.encryptECB(plaintext, keyBytes);

            log.debug("SM4加密成功 - 模式: {}, 原文长度: {}, 密文长度: {}",
                encryptionMode, plaintext.length(), result.length());
            return result;

        } catch (Exception e) {
            log.error("SM4加密失败 - 模式: {}, 原文长度: {}", encryptionMode, plaintext.length(), e);
            throw new RuntimeException("SM4加密失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String decrypt(String ciphertext) {
        if (ciphertext == null) {
            return null;
        }

        if (ciphertext.isEmpty()) {
            return "";
        }

        try {
            // 首先尝试使用配置的模式解密
            String result = decryptWithMode(ciphertext, useCBCMode);

            log.debug("SM4解密成功 - 模式: {}, 密文长度: {}, 明文长度: {}",
                encryptionMode, ciphertext.length(), result.length());
            return result;

        } catch (Exception primaryException) {
            // 如果启用了降级模式，尝试使用另一种模式解密
            if (fallbackEnabled) {
                try {
                    String result = decryptWithMode(ciphertext, !useCBCMode);

                    log.warn("SM4解密降级成功 - 原模式: {}, 降级模式: {}, 密文: {}",
                        encryptionMode, useCBCMode ? "ECB" : "CBC",
                        ciphertext.substring(0, Math.min(32, ciphertext.length())));
                    return result;

                } catch (Exception fallbackException) {
                    log.error("SM4解密完全失败 - 密文: {}, 主要错误: {}, 降级错误: {}",
                        ciphertext.substring(0, Math.min(32, ciphertext.length())),
                        primaryException.getMessage(), fallbackException.getMessage());
                }
            }

            log.error("SM4解密失败 - 模式: {}, 密文: {}",
                encryptionMode, ciphertext.substring(0, Math.min(32, ciphertext.length())), primaryException);
            throw new RuntimeException("SM4解密失败: " + primaryException.getMessage(), primaryException);
        }
    }

    /**
     * 使用指定模式解密
     */
    private String decryptWithMode(String ciphertext, boolean useCBC) throws Exception {
        return useCBC ?
            SM4EncryptorUtilEnhanced.decryptCBC(ciphertext, keyBytes) :
            SM4EncryptorUtilEnhanced.decryptECB(ciphertext, keyBytes);
    }

    /**
     * 是否启用降级模式
     */
    public boolean isFallbackEnabled() {
        return fallbackEnabled;
    }

    /**
     * 验证密钥是否有效
     */
    public boolean isKeyValid() {
        return SM4EncryptorUtilEnhanced.validateKey(keyBytes);
    }

    /**
     * 测试加解密功能
     */
    public boolean testEncryption() {
        try {
            String testText = "SM4加密测试_" + System.currentTimeMillis();
            String encrypted = encrypt(testText);
            String decrypted = decrypt(encrypted);

            boolean success = testText.equals(decrypted);
            log.info("SM4加密器自测试 - 结果: {}, 模式: {}", success ? "通过" : "失败", encryptionMode);
            return success;

        } catch (Exception e) {
            log.error("SM4加密器自测试失败", e);
            return false;
        }
    }
}