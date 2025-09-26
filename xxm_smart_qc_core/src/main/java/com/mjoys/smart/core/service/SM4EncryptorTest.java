package com.mjoys.smart.core.service;

import com.mjoys.smart.utils.SM4EncryptorUtilEnhanced;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @Title: SM4EncryptorTest
 * @Author Yaojh
 * @Package com.mjoys.sharding.core.util
 * @Date 2025/9/18 15:15
 * @description: SM4加密工具类单元测试
 */
@DisplayName("SM4加密工具类测试")
class SM4EncryptorTest {
    private static final Logger logger = LoggerFactory.getLogger(SM4EncryptorTest.class);
    
    private byte[] testKey;
    private String testPlaintext;
    
    @BeforeEach
    void setUp() throws Exception {
        // 生成测试密钥
        testKey = SM4EncryptorUtilEnhanced.generateKey();
        testPlaintext = "Mjoys@123";
        
        logger.info("测试环境初始化完成 - 密钥长度: {} 字节, 测试文本: {}", 
            testKey.length, testPlaintext);
    }
    
    @Test
    @DisplayName("密钥生成测试")
    void testKeyGeneration() throws Exception {
        // 测试密钥生成
        byte[] key1 = SM4EncryptorUtilEnhanced.generateKey();
        byte[] key2 = SM4EncryptorUtilEnhanced.generateKey();
        
        // 验证密钥长度
        assertEquals(16, key1.length, "SM4密钥长度应为16字节");
        assertEquals(16, key2.length, "SM4密钥长度应为16字节");
        
        // 验证密钥随机性（两次生成的密钥应该不同）
        assertFalse(java.util.Arrays.equals(key1, key2), "两次生成的密钥应该不同");
        
        // 测试Base64密钥生成
        String base64Key = SM4EncryptorUtilEnhanced.generateBase64Key();
        assertNotNull(base64Key, "Base64密钥不应为空");
        assertTrue(SM4EncryptorUtilEnhanced.validateBase64Key(base64Key), "Base64密钥格式应有效");
        
        logger.info("密钥生成测试通过 - Base64密钥: {}", base64Key);
    }
    
    @Test
    @DisplayName("CBC模式加解密测试")
    void testCBCEncryption() throws Exception {
        // 加密
        String encrypted = SM4EncryptorUtilEnhanced.encryptCBC(testPlaintext, testKey);
        assertNotNull(encrypted, "加密结果不应为空");
        assertNotEquals(testPlaintext, encrypted, "加密后应与原文不同");
        
        // 解密
        String decrypted = SM4EncryptorUtilEnhanced.decryptCBC(encrypted, testKey);
        assertEquals(testPlaintext, decrypted, "解密后应与原文相同");
        
        logger.info("CBC模式测试通过 - 原文长度: {}, 密文长度: {}", 
            testPlaintext.length(), encrypted.length());
    }
    
    @Test
    @DisplayName("ECB模式加解密测试")
    void testECBEncryption() throws Exception {
        // 加密
        String encrypted = SM4EncryptorUtilEnhanced.encryptECB(testPlaintext, testKey);
        assertNotNull(encrypted, "加密结果不应为空");
        assertNotEquals(testPlaintext, encrypted, "加密后应与原文不同");
        
        // 解密
        String decrypted = SM4EncryptorUtilEnhanced.decryptECB(encrypted, testKey);
        assertEquals(testPlaintext, decrypted, "解密后应与原文相同");
        
        logger.info("ECB模式测试通过 - 原文长度: {}, 密文长度: {}", 
            testPlaintext.length(), encrypted.length());
    }
    
    @Test
    @DisplayName("CBC与ECB模式差异测试")
    void testModesDifference() throws Exception {
        // 使用相同密钥和明文，CBC和ECB的密文应该不同
        String cbcEncrypted = SM4EncryptorUtilEnhanced.encryptCBC(testPlaintext, testKey);
        String ecbEncrypted = SM4EncryptorUtilEnhanced.encryptECB(testPlaintext, testKey);
        
        assertNotEquals(cbcEncrypted, ecbEncrypted, "CBC和ECB模式的密文应该不同");
        
        // 但解密后都应该得到相同的明文
        String cbcDecrypted = SM4EncryptorUtilEnhanced.decryptCBC(cbcEncrypted, testKey);
        String ecbDecrypted = SM4EncryptorUtilEnhanced.decryptECB(ecbEncrypted, testKey);
        
        assertEquals(testPlaintext, cbcDecrypted, "CBC解密应正确");
        assertEquals(testPlaintext, ecbDecrypted, "ECB解密应正确");
        
        logger.info("模式差异测试通过 - CBC密文长度: {}, ECB密文长度: {}", 
            cbcEncrypted.length(), ecbEncrypted.length());
    }
    
    @Test
    @DisplayName("边界条件测试")
    void testBoundaryConditions() throws Exception {
        // 测试空字符串
        assertThrows(IllegalArgumentException.class, () -> 
            SM4EncryptorUtilEnhanced.encryptCBC("", testKey), "空字符串应抛出异常");
        
        // 测试null
        assertThrows(IllegalArgumentException.class, () -> 
            SM4EncryptorUtilEnhanced.encryptCBC(null, testKey), "null应抛出异常");
        
        // 测试无效密钥
        byte[] invalidKey = new byte[8]; // 错误长度
        assertThrows(IllegalArgumentException.class, () -> 
            SM4EncryptorUtilEnhanced.encryptCBC(testPlaintext, invalidKey), "无效密钥应抛出异常");
        
        // 测试null密钥
        assertThrows(IllegalArgumentException.class, () -> 
            SM4EncryptorUtilEnhanced.encryptCBC(testPlaintext, null), "null密钥应抛出异常");
        
        logger.info("边界条件测试通过");
    }
    
    @Test
    @DisplayName("密钥验证测试")
    void testKeyValidation() {
        // 有效密钥
        assertTrue(SM4EncryptorUtilEnhanced.validateKey(testKey), "有效密钥应通过验证");
        
        // 无效密钥
        assertFalse(SM4EncryptorUtilEnhanced.validateKey(null), "null密钥应验证失败");
        assertFalse(SM4EncryptorUtilEnhanced.validateKey(new byte[8]), "错误长度密钥应验证失败");
        assertFalse(SM4EncryptorUtilEnhanced.validateKey(new byte[32]), "错误长度密钥应验证失败");
        
        // Base64密钥验证
        String validBase64Key = Base64.getEncoder().encodeToString(testKey);
        assertTrue(SM4EncryptorUtilEnhanced.validateBase64Key(validBase64Key), "有效Base64密钥应通过验证");
        
        assertFalse(SM4EncryptorUtilEnhanced.validateBase64Key(null), "null Base64密钥应验证失败");
        assertFalse(SM4EncryptorUtilEnhanced.validateBase64Key(""), "空Base64密钥应验证失败");
        assertFalse(SM4EncryptorUtilEnhanced.validateBase64Key("invalid_base64"), "无效Base64应验证失败");
        
        logger.info("密钥验证测试通过");
    }
    
    @Test
    @DisplayName("性能测试")
    void testPerformance() throws Exception {
        int iterations = 1000;
        String testData = "性能测试数据_" + "A".repeat(100); // 100字符测试数据
        
        // CBC模式性能测试
        long cbcStartTime = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            String encrypted = SM4EncryptorUtilEnhanced.encryptCBC(testData, testKey);
            SM4EncryptorUtilEnhanced.decryptCBC(encrypted, testKey);
        }
        long cbcEndTime = System.currentTimeMillis();
        long cbcDuration = cbcEndTime - cbcStartTime;
        
        // ECB模式性能测试
        long ecbStartTime = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            String encrypted = SM4EncryptorUtilEnhanced.encryptECB(testData, testKey);
            SM4EncryptorUtilEnhanced.decryptECB(encrypted, testKey);
        }
        long ecbEndTime = System.currentTimeMillis();
        long ecbDuration = ecbEndTime - ecbStartTime;
        
        logger.info("性能测试完成 - {} 次迭代, CBC耗时: {}ms, ECB耗时: {}ms", 
            iterations, cbcDuration, ecbDuration);
        
        // 性能应该在合理范围内（这里设置一个宽松的限制）
        assertTrue(cbcDuration < 10000, "CBC模式性能应在10秒内完成1000次操作");
        assertTrue(ecbDuration < 10000, "ECB模式性能应在10秒内完成1000次操作");
    }
    
    @Test
    @DisplayName("中文字符测试")
    void testChineseCharacters() throws Exception {
        String chineseText = "这是一个包含中文字符的测试文本：你好世界！123ABC";
        
        // CBC模式测试
        String cbcEncrypted = SM4EncryptorUtilEnhanced.encryptCBC(chineseText, testKey);
        String cbcDecrypted = SM4EncryptorUtilEnhanced.decryptCBC(cbcEncrypted, testKey);
        assertEquals(chineseText, cbcDecrypted, "CBC模式中文字符处理应正确");
        
        // ECB模式测试
        String ecbEncrypted = SM4EncryptorUtilEnhanced.encryptECB(chineseText, testKey);
        String ecbDecrypted = SM4EncryptorUtilEnhanced.decryptECB(ecbEncrypted, testKey);
        assertEquals(chineseText, ecbDecrypted, "ECB模式中文字符处理应正确");
        
        logger.info("中文字符测试通过 - 原文: {}", chineseText);
    }
    
    @Test
    @DisplayName("实际密码加密测试")
    void testRealPasswordEncryption() throws Exception {
        // 实际的数据库密码（请替换为你的真实密码）
        String dbPassword = "Mjoys@123";
        
        // 实际的Redis密码（请替换为你的真实密码）
        String redisPassword = "Mjoys@123";
        
//        // 使用固定密钥用于生产环境（请替换为你自己的密钥）
//        // 方式1：使用固定的Base64密钥（推荐）
        String fixedBase64Key = "B2ccTyotOr8cPdS7V2XV1Q=="; // ← 请替换为你的固定密钥
        
         //方式2：如果你想生成一个新的固定密钥，取消下面这行的注释，运行一次后复制密钥到上面
//         String fixedBase64Key = SM4EncryptorUtilEnhanced.generateBase64Key();
        
        byte[] fixedKey = Base64.getDecoder().decode(fixedBase64Key);
        
        // 加密数据库密码
        String encryptedDbPassword = SM4EncryptorUtilEnhanced.encryptCBC(dbPassword, fixedKey);
        String decryptedDbPassword = SM4EncryptorUtilEnhanced.decryptCBC(encryptedDbPassword, fixedKey);
        assertEquals(dbPassword, decryptedDbPassword, "数据库密码加解密应正确");
        
        // 加密Redis密码
        String encryptedRedisPassword = SM4EncryptorUtilEnhanced.encryptCBC(redisPassword, fixedKey);
        String decryptedRedisPassword = SM4EncryptorUtilEnhanced.decryptCBC(encryptedRedisPassword, fixedKey);
        assertEquals(redisPassword, decryptedRedisPassword, "Redis密码加解密应正确");
        
        System.out.println("实际密码加密测试通过");
        System.out.println("固定密钥(Base64): " + fixedBase64Key);
        System.out.println("数据库密码加密结果: " + encryptedDbPassword);
        System.out.println("Redis密码加密结果: " + encryptedRedisPassword);
        
        // 输出配置建议
        System.out.println("=== 配置建议 ===");
        System.out.println("1. 设置系统属性: -Dsm4.key=" + fixedBase64Key);
        System.out.println("2. 数据库密码占位符: ${db.password::" + encryptedDbPassword + "}");
        System.out.println("3. Redis密码配置: password: " + encryptedRedisPassword);
    }
}