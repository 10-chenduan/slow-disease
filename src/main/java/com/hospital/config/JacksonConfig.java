package com.hospital.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/**
 * Jackson配置类
 * 解决Hibernate懒加载代理序列化问题
 * 注意：所有实体类已添加 @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) 注解
 */
@Configuration
public class JacksonConfig {
    
    @Bean
    @Primary
    public ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
        ObjectMapper mapper = builder.build();
        
        // 配置忽略空Bean（避免序列化空对象时出错）
        mapper.configure(com.fasterxml.jackson.databind.SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        
        // 注意：不再使用 Hibernate5Module，因为：
        // 1. Hibernate5Module 使用 javax.persistence，与 Spring Boot 3.x 的 jakarta.persistence 不兼容
        // 2. 所有实体类已添加 @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) 注解
        // 3. 在 Service 层使用 JOIN FETCH 确保关联实体被正确加载
        
        return mapper;
    }
}

