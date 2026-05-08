package com.hospital.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger配置类
 * 只有在Swagger依赖存在时才会加载
 */
@Configuration
@ConditionalOnClass(name = "io.swagger.v3.oas.models.OpenAPI")
public class SwaggerConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("居家康复和远程随访管理平台 API")
                        .version("2.0.0")
                        .description("居家康复与远程随访管理 REST 接口（医护端 /admin、患者端 /patient、认证 /auth）")
                        .contact(new Contact()
                                .name("居家康复和远程随访管理平台")
                                .email("support@example.com"))
                        .license(new License()
                                .name("内部使用")))
                .addSecurityItem(new SecurityRequirement().addList("JWT令牌"))
                .components(new Components()
                        .addSecuritySchemes("JWT令牌",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("在请求头 Authorization 中携带：Bearer {token}")));
    }

    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("居家康复｜01-认证与登录")
                .pathsToMatch("/auth/**")
                .build();
    }

    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
                .group("居家康复｜02-医护管理端")
                .pathsToMatch("/admin/**")
                .build();
    }

    @Bean
    public GroupedOpenApi patientApi() {
        return GroupedOpenApi.builder()
                .group("居家康复｜03-患者端")
                .pathsToMatch("/patient/**")
                .build();
    }

}

