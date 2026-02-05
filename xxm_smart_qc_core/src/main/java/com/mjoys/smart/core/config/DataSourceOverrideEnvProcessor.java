package com.mjoys.smart.core.config;

import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import com.mjoys.smart.common.constants.SystemConstant;
import org.apache.commons.codec.binary.Hex;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * DataSource 密码解密处理器
 * 在应用启动前解密配置文件中的加密密码
 *
 * @Author wuyr
 * @Date 2025/5/15
 */
public class DataSourceOverrideEnvProcessor implements EnvironmentPostProcessor {

    private static final String DATASOURCE_PASSWORD_KEY = "spring.datasource.password";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String originPwd = environment.getProperty(DATASOURCE_PASSWORD_KEY);

        if (originPwd == null || originPwd.isEmpty()) {
            return;
        }

        try {
            SM4 sm4 = SmUtil.sm4(Hex.decodeHex(SystemConstant.DEC_KEY));
            String decryptPassword = sm4.decryptStr(originPwd, StandardCharsets.UTF_8);

            Map<String, Object> map = new HashMap<>();
            map.put(DATASOURCE_PASSWORD_KEY, decryptPassword);

            // 添加到最前，优先级高于 application.yml
            environment.getPropertySources().addFirst(new MapPropertySource("customDatasourceProps", map));
        } catch (Exception e) {
            throw new RuntimeException("数据库密码解密失败", e);
        }
    }

}
