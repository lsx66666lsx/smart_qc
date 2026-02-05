package com.mjoys.smart.core.config;

import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import com.mjoys.smart.common.constants.SystemConstant;
import org.apache.commons.codec.binary.Hex;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;

@Configuration
public class RedissonConfig {

    @Value("${spring.data.redis.host}")
    private String host;
    @Value("${spring.data.redis.port}")
    private String port;
    @Value("${spring.data.redis.password}")
    private String password;


    @Bean
    @ConditionalOnProperty(value = "spring.data.redis.mode", havingValue = "standalone")
    public RedissonClient standaloneRedissonClient() throws Exception {
        SM4 sm4 = SmUtil.sm4(Hex.decodeHex(SystemConstant.DEC_KEY));
        String redisPassword = sm4.decryptStr(password, StandardCharsets.UTF_8);

        Config config = new Config();

        config.setCodec(new StringCodec(StandardCharsets.UTF_8))
                .useSingleServer()
                .setPingConnectionInterval(1000)
                .setTimeout(5000)
                .setUsername("default")
                .setPassword(redisPassword)
                .setAddress("redis://" + host + ":" + port);
        return (Redisson) Redisson.create(config);
    }
}