package com.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * 电商数据管理系统 - Spring Boot 应用主类
 * 
 * 功能说明：
 * - 提供商品管理RESTful API
 * - 支持完整的CRUD操作
 * - 集成健康检查和监控
 * 
 * @author ecommerce-team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
public class EcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }
}
