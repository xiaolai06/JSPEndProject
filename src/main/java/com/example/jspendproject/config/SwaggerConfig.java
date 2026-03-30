package com.example.jspendproject.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    /**
     * 【新增】全局 OpenAPI 配置，开启 JWT 认证支持
     * 这样在 Swagger 页面右上角会出现一个 "Authorize" 按钮
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("BearerToken", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("在这里输入你的 JWT Token，无需加 Bearer 前缀")))
                .addSecurityItem(new SecurityRequirement().addList("BearerToken"));
    }

    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("0. 认证与个人中心")
                .pathsToMatch("/api/auth/**", "/api/user/**")
                .build();
    }

    @Bean
    public GroupedOpenApi studentApi() {
        return GroupedOpenApi.builder()
                .group("1. 学生端业务")
                // 包含学生专有接口和共用的考试/练习接口
                .pathsToMatch("/api/student/**", "/api/practice/**", "/api/mistakes/**")
                .build();
    }

    @Bean
    public GroupedOpenApi teacherApi() {
        return GroupedOpenApi.builder()
                .group("2. 教师端业务")
                // 包含教师管理班级、题库、考试和统计的接口
                .pathsToMatch("/api/teacher/**", "/api/classes/**", "/api/banks/**", "/api/questions/**", "/api/exams/**", "/api/statistics/**")
                .build();
    }

    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
                .group("3. 系统管理端")
                .pathsToMatch("/api/admin/**")
                .build();
    }
}