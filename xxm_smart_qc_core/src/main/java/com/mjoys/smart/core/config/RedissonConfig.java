package com.mjoys.smart.core.config;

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
    @ConditionalOnProperty(value = "spring.redis.redisson.mode", havingValue = "standalone")
    public RedissonClient standaloneRedissonClient() throws Exception {
        Config config = new Config();

        config.setCodec(new StringCodec())
                .useSingleServer()
                .setPingConnectionInterval(1000)
                .setTimeout(5000)
                .setPassword(password)
                .setAddress("redis://" + host + ":" + port);
        //指定序列化方式防止升级导致日期格式不匹配的错误
        // 使用StringCodec作为默认编解码器，避免使用Kryo5Codec时出现未注册类的问题
        config.setCodec(new StringCodec(StandardCharsets.UTF_8));
        return (Redisson) Redisson.create(config);
    }
}