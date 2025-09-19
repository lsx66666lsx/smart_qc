package com.mjoys.smart.core;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableFeignClients(basePackages = {"com.mjoys.smart.feign", "com.mjoys.feign"})
@SpringBootApplication
@ComponentScan(basePackages =  {"com.mjoys","com.mjoys.smart.*"})
@MapperScan("com.mjoys.smart.core.mapper")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}
