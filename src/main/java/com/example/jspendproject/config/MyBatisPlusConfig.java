package com.example.jspendproject.config;

import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

/**
 * MyBatis-Plus 核心手动装配配置类
 * 用于解决 Spring Boot 高版本下自动装配 SqlSessionFactory 失效的问题
 */
@Configuration
public class MyBatisPlusConfig {

    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        // 使用 MyBatis-Plus 专用的会话工厂构建器
        MybatisSqlSessionFactoryBean sessionFactory = new MybatisSqlSessionFactoryBean();

        // 1. 将 Spring Boot 已加载好的底层 DataSource 强行注入给 MyBatis
        sessionFactory.setDataSource(dataSource);

        // 2. 映射实体类别名（对应你 application.yml 中的 type-aliases-package）
        sessionFactory.setTypeAliasesPackage("com.example.jspendproject.entity");

        // 3. 映射 XML 文件位置（对应你 application.yml 中的 mapper-locations）
        sessionFactory.setMapperLocations(
                new PathMatchingResourcePatternResolver().getResources("classpath*:/mapper/**/*.xml")
        );

        // 返回装配好的对象，纳入 Spring IoC 容器管理
        return sessionFactory.getObject();
    }
}