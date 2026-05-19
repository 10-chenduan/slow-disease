 package com.hospital;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 居家康复和远程随访管理平台启动类
 */
@SpringBootApplication
@MapperScan("com.hospital.mapper")
public class SlowDiseaseApplication {
    public static void main(String[] args) {
        SpringApplication.run(SlowDiseaseApplication.class, args);
    }
}


