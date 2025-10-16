package com.mjoys.smart.core.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestempConfig {
    @Bean
    public RestTemplate longResttemplate(){
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        // 连接、读取超时 3秒
        requestFactory.setConnectTimeout(300 * 1000);
        requestFactory.setReadTimeout(300 * 1000);
        return new RestTemplate(requestFactory);
    }
}