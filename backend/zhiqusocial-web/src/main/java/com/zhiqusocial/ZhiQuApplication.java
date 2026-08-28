package com.zhiqusocial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ZhiQuApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhiQuApplication.class, args);
        System.out.println("============================================");
        System.out.println("  志趣同城社交系统启动成功!");
        System.out.println("  http://localhost:8080");
        System.out.println("============================================");
    }
}
