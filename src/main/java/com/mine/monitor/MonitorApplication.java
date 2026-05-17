package com.mine.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MonitorApplication {
    public static void main(String[] args) {
        SpringApplication.run(MonitorApplication.class, args);
        System.out.println("========================================");
        System.out.println("  矿洞环境监测系统后端启动成功！");
        System.out.println("  API地址: http://localhost:8082/api");
        System.out.println("========================================");
    }
}