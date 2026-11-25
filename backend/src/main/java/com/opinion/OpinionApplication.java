package com.opinion;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 高校网络舆情监控与情感分析系统 - 启动类
 * 
 * @author opinion-system
 */
@SpringBootApplication
@MapperScan("com.opinion.mapper")
@EnableScheduling
@EnableAsync
public class OpinionApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpinionApplication.class, args);
        System.out.println("============================================");
        System.out.println("  高校网络舆情监控与情感分析系统启动成功！");
        System.out.println("  后端地址: http://localhost:8081/api");
        System.out.println("============================================");
    }
}
