package com.example.jspendproject;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.jspendproject.mapper") // 扫描你的 Mapper 接口目录
public class JspEndProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(JspEndProjectApplication.class, args);
    }
}