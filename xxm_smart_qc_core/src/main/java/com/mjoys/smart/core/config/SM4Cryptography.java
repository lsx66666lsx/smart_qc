package com.mjoys.smart.core.config;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SM4加密解密工具类
 */
public class SM4Cryptography {
    private static final Logger LOGGER = LoggerFactory.getLogger(SM4Cryptography.class);

    /**
     * 使用SM4算法解密数据库密码
     * @param encryptedPassword 加密的密码（16进制字符串）
     * @param decryptKey 解密密钥（16进制字符串）
     * @return 解密后的密码
     */
    public static String decryptPassword(String encryptedPassword, String decryptKey) {
        if (StringUtils.isBlank(decryptKey) || StringUtils.isBlank(encryptedPassword)) {
            LOGGER.warn("解密密钥或加密密码为空，返回原始密码");
            return encryptedPassword;
        }

        try {
            // 验证输入格式
            if (!isValidHex(encryptedPassword)) {
                LOGGER.warn("加密密码不是有效的16进制字符串: {}, 返回原始密码", encryptedPassword);
                return encryptedPassword;
            }
            
            if (!isValidHex(decryptKey)) {
                LOGGER.error("解密密钥不是有效的16进制字符串: {}, 返回原始密码", decryptKey);
                return encryptedPassword;
            }

            // 使用SM4解密
            SM4 sm4 = SmUtil.sm4(HexUtil.decodeHex(decryptKey));
            String decryptedPassword = sm4.decryptStr(encryptedPassword, CharsetUtil.CHARSET_UTF_8);
            LOGGER.info("数据库密码SM4解密成功");
            return decryptedPassword;
        } catch (Exception e) {
            LOGGER.error("数据库密码SM4解密失败，使用原始密码。错误信息: {}", e.getMessage());
            LOGGER.debug("SM4解密详细错误", e);
            return encryptedPassword;
        }
    }
    
    /**
     * 验证字符串是否为有效的16进制格式
     * @param hex 待验证的字符串
     * @return true如果是有效的16进制字符串
     */
    private static boolean isValidHex(String hex) {
        if (StringUtils.isBlank(hex)) {
            return false;
        }
        // 16进制字符串长度必须是偶数
        if (hex.length() % 2 != 0) {
            return false;
        }
        // 只能包含0-9, a-f, A-F
        return hex.matches("^[0-9a-fA-F]+$");
    }
}