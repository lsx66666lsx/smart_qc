package com.mjoys.smart.core.config;

import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import com.mjoys.smart.common.constants.SystemConstant;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.redisson.config.ClusterServersConfig;
import org.redisson.config.Config;
import org.redisson.config.SentinelServersConfig;
import org.redisson.config.SingleServerConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class RedissonConfig {

    @Autowired
    private RedisProperties redisProperties;

    @Value("${spring.data.redis.mode:}")
    private String mode;
    @Bean
    public Redisson redisson() throws Exception {
        SM4 sm4 = SmUtil.sm4(Hex.decodeHex(SystemConstant.DEC_KEY));
        String redisPassword1 = sm4.decryptStr(redisProperties.getPassword(), StandardCharsets.UTF_8);


        Config config = new Config();
        if("sentinel".equals(mode)){
            String sentinelPassword1 = null;
            if(Strings.isNotBlank(redisProperties.getSentinel().getPassword())){
                sentinelPassword1 = sm4.decryptStr(redisProperties.getSentinel().getPassword(), StandardCharsets.UTF_8);
            }

            List<String> sentinelNodeList = new ArrayList<>();
            for (String s : redisProperties.getSentinel().getNodes()) {
                sentinelNodeList.add("redis://" + s);
            }
            SentinelServersConfig sentinelServersConfig = config.useSentinelServers().setMasterName(redisProperties.getSentinel().getMaster())
                    .addSentinelAddress(sentinelNodeList.toArray(new String[0]));
            sentinelServersConfig.setPassword(redisPassword1);
            sentinelServersConfig.setSentinelPassword(sentinelPassword1);
            if (StringUtils.isNotBlank(redisProperties.getUsername())) {
                sentinelServersConfig.setUsername(redisProperties.getUsername());
            }

        }else if("cluster".equals(mode)){
            //redisson版本是3.5，集群的ip前面要加上“redis://”，不然会报错，3.2版本可不加
            List<String> clusterNodes = new ArrayList<>();
            for (String s : redisProperties.getCluster().getNodes()) {
                clusterNodes.add("redis://" + s);
            }
            ClusterServersConfig clusterServersConfig = config.useClusterServers()
                    .addNodeAddress(clusterNodes.toArray(new String[0]));
            clusterServersConfig.setPassword(redisPassword1);
            if (StringUtils.isNotBlank(redisProperties.getUsername())) {
                clusterServersConfig.setUsername(redisProperties.getUsername());
            }
        }else {
            //默认单节点
            SingleServerConfig singleServerConfig = config.useSingleServer().setAddress("redis://" + redisProperties.getHost() + ":" + redisProperties.getPort()).setPassword(redisPassword1);
            if (StringUtils.isNotBlank(redisProperties.getUsername())) {
                singleServerConfig.setUsername(redisProperties.getUsername());
            }
        }

        //指定序列化方式防止升级导致日期格式不匹配的错误
        config.setCodec(new StringCodec(StandardCharsets.UTF_8));
        return (Redisson) Redisson.create(config);
    }
}