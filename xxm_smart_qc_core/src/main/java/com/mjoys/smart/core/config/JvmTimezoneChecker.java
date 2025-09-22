package com.mjoys.smart.core.config;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import java.time.ZoneId;
import java.util.TimeZone;

@Component
public class JvmTimezoneChecker {

    @PostConstruct
    public void printTimezone() {
        // 1. 打印JVM默认时区（旧API，影响Date、Calendar等）
        TimeZone defaultTz = TimeZone.getDefault();
        System.out.println("[JVM时区] 默认时区（TimeZone）：" + defaultTz.getID() + "，显示名：" + defaultTz.getDisplayName());

        // 2. 打印Java 8+的系统默认时区（影响LocalDateTime.now()）
        ZoneId systemTz = ZoneId.systemDefault();
        System.out.println("[JVM时区] 系统时区（ZoneId）：" + systemTz.getId());

        // 3. 打印JVM启动参数中的user.timezone（优先级最高）
        String userTz = System.getProperty("user.timezone");
        System.out.println("[JVM时区] user.timezone参数：" + (userTz == null ? "未设置" : userTz));

        // 4. 打印环境变量TZ（JVM会优先读取）
        String envTz = System.getenv("TZ");
        System.out.println("[JVM时区] 环境变量TZ：" + (envTz == null ? "未设置" : envTz));
    }
}