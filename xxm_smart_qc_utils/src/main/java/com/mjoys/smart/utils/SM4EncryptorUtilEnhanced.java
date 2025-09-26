package com.mjoys.smart.utils;

import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.encoders.Hex;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Title: SM4EncryptorUtilEnhanced
 * @Author Yaojh
 * @Package com.mjoys.sharding.core.util
 * @Date 2025/9/18 14:30
 * @description: 增强版SM4加密工具类 - 支持CBC模式、IV向量、性能优化
 */
@Slf4j
public class SM4EncryptorUtilEnhanced {

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    private static final String ALGORITHM_NAME = "SM4";
    private static final String ALGORITHM_CBC = "SM4/CBC/PKCS5Padding";
    private static final String ALGORITHM_ECB = "SM4/ECB/PKCS5Padding"; // 保持向后兼容
    private static final int IV_LENGTH = 16; // SM4 IV长度为16字节

    // Cipher对象池，提升性能
    private static final ConcurrentHashMap<String, Cipher> CIPHER_POOL = new ConcurrentHashMap<>();

    /**
     * 生成 SM4 密钥（128位）
     */
    public static byte[] generateKey() throws Exception {
        try {
            KeyGenerator kg = KeyGenerator.getInstance(ALGORITHM_NAME, "BC");
            kg.init(128);
            byte[] key = kg.generateKey().getEncoded();
            return key;
        } catch (Exception e) {
            log.error("SM4密钥生成失败", e);
            throw new RuntimeException("SM4密钥生成失败: " + e.getMessage(), e);
        }
    }

    /**
     * 生成Base64编码的SM4密钥
     */
    public static String generateBase64Key() throws Exception {
        return Base64.getEncoder().encodeToString(generateKey());
    }

    /**
     * 生成随机IV向量
     */
    public static byte[] generateIV() {
        byte[] iv = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    /**
     * CBC模式加密
     * @param content 明文内容
     * @param key 密钥
     * @return IV+密文的Hex字符串（前32个字符为IV）
     */
    public static String encryptCBC(String content, byte[] key) throws Exception {
        if (content == null || content.isEmpty()) {
            throw new IllegalArgumentException("加密内容不能为空");
        }
        if (key == null || key.length != 16) {
            throw new IllegalArgumentException("SM4密钥长度必须为16字节");
        }

        try {
            byte[] iv = generateIV();
            SecretKeySpec keySpec = new SecretKeySpec(key, ALGORITHM_NAME);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);

            Cipher cipher = getCipher(ALGORITHM_CBC);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

            byte[] encrypted = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));

            // 将IV和密文拼接后转为Hex
            byte[] result = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, result, 0, iv.length);
            System.arraycopy(encrypted, 0, result, iv.length, encrypted.length);

            String hexResult = Hex.toHexString(result);
            return hexResult;

        } catch (Exception e) {
            log.error("SM4-CBC加密失败，原文长度: {}", content.length(), e);
            throw new RuntimeException("SM4-CBC加密失败: " + e.getMessage(), e);
        }
    }

    /**
     * CBC模式解密
     * @param hexContent IV+密文的Hex字符串
     * @param key 密钥
     * @return 明文内容
     */
    public static String decryptCBC(String hexContent, byte[] key) throws Exception {
        if (hexContent == null || hexContent.trim().isEmpty()) {
            return "";
        }
        if (key == null || key.length != 16) {
            throw new IllegalArgumentException("SM4密钥长度必须为16字节");
        }

        try {
            byte[] data = Hex.decode(hexContent);
            if (data.length < IV_LENGTH) {
                throw new IllegalArgumentException("密文长度不足，无法提取IV向量");
            }

            // 分离IV和密文
            byte[] iv = new byte[IV_LENGTH];
            byte[] encrypted = new byte[data.length - IV_LENGTH];
            System.arraycopy(data, 0, iv, 0, IV_LENGTH);
            System.arraycopy(data, IV_LENGTH, encrypted, 0, encrypted.length);

            SecretKeySpec keySpec = new SecretKeySpec(key, ALGORITHM_NAME);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);

            Cipher cipher = getCipher(ALGORITHM_CBC);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

            byte[] decrypted = cipher.doFinal(encrypted);
            String result = new String(decrypted, StandardCharsets.UTF_8);

            return result;

        } catch (Exception e) {
            log.error("SM4-CBC解密失败，密文: {}", hexContent.substring(0, Math.min(32, hexContent.length())), e);
            throw new RuntimeException("SM4-CBC解密失败: " + e.getMessage(), e);
        }
    }

    /**
     * ECB模式加密（向后兼容）
     */
    public static String encryptECB(String content, byte[] key) throws Exception {
        if (content == null || content.isEmpty()) {
            throw new IllegalArgumentException("加密内容不能为空");
        }
        if (key == null || key.length != 16) {
            throw new IllegalArgumentException("SM4密钥长度必须为16字节");
        }

        try {
            SecretKeySpec keySpec = new SecretKeySpec(key, ALGORITHM_NAME);
            Cipher cipher = getCipher(ALGORITHM_ECB);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);

            byte[] encrypted = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
            String result = Hex.toHexString(encrypted);

            return result;

        } catch (Exception e) {
            log.error("SM4-ECB加密失败，原文长度: {}", content.length(), e);
            throw new RuntimeException("SM4-ECB加密失败: " + e.getMessage(), e);
        }
    }

    /**
     * ECB模式解密（向后兼容）
     */
    public static String decryptECB(String hexContent, byte[] key) throws Exception {
        if (hexContent == null || hexContent.trim().isEmpty()) {
            return "";
        }
        if (key == null || key.length != 16) {
            throw new IllegalArgumentException("SM4密钥长度必须为16字节");
        }

        try {
            SecretKeySpec keySpec = new SecretKeySpec(key, ALGORITHM_NAME);
            Cipher cipher = getCipher(ALGORITHM_ECB);
            cipher.init(Cipher.DECRYPT_MODE, keySpec);

            byte[] decrypted = cipher.doFinal(Hex.decode(hexContent));
            String result = new String(decrypted, StandardCharsets.UTF_8);

            return result;

        } catch (Exception e) {
            log.error("SM4-ECB解密失败，密文: {}", hexContent.substring(0, Math.min(32, hexContent.length())), e);
            throw new RuntimeException("SM4-ECB解密失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取Cipher对象（使用对象池提升性能）
     */
    private static Cipher getCipher(String transformation) throws Exception {
        return CIPHER_POOL.computeIfAbsent(transformation, t -> {
            try {
                return Cipher.getInstance(t, "BC");
            } catch (Exception e) {
                throw new RuntimeException("创建Cipher失败: " + e.getMessage(), e);
            }
        });
    }

    /**
     * 验证密钥格式
     */
    public static boolean validateKey(byte[] key) {
        return key != null && key.length == 16;
    }

    /**
     * 验证Base64密钥格式
     */
    public static boolean validateBase64Key(String base64Key) {
        if (base64Key == null || base64Key.trim().isEmpty()) {
            return false;
        }
        try {
            byte[] key = Base64.getDecoder().decode(base64Key);
            return validateKey(key);
        } catch (Exception e) {
            return false;
        }
    }
}