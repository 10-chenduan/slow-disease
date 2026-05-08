package com.hospital.config;

import com.hospital.interceptor.JwtInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置。
 *
 * <p>这里做两件事：</p>
 * <ul>
 *   <li>统一 CORS：让前端开发服务器（或不同域名）可调用后端 API</li>
 *   <li>注册 JWT 拦截器：对管理端与患者端接口做登录态校验</li>
 * </ul>
 *
 * <p>为什么不使用 Spring Security：</p>
 * <ul>
 *   <li>当前项目使用拦截器实现“是否登录”的最小闭环</li>
 *   <li>调试成本更低，但权限模型（细粒度鉴权）需要另行扩展</li>
 * </ul>
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @NonNull
    private final JwtInterceptor jwtInterceptor;

    public WebConfig(@NonNull JwtInterceptor jwtInterceptor) {
        this.jwtInterceptor = jwtInterceptor;
    }

    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        registry.addInterceptor((HandlerInterceptor) jwtInterceptor)
                .addPathPatterns("/admin/**", "/patient/**")
                .excludePathPatterns(
                        "/auth/**",
                        "/error",
                        "/swagger-ui/**", "/swagger-ui.html", "/doc.html", "/v3/api-docs/**", "/swagger-resources/**", "/webjars/**",
                        "/js/**", "/css/**", "/static/**", "/public/**", "/assets/**", "/images/**", "/fonts/**",
                        "/login", "/register/**",
                        "**/*.js", "**/*.css", "**/*.html", "**/*.png", "**/*.jpg", "**/*.jpeg", "**/*.gif",
                        "**/*.svg", "**/*.ico", "**/*.woff", "**/*.woff2", "**/*.ttf", "**/*.eot"
                );
    }

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:./uploads/images/")
                // 训练照片等静态资源：允许浏览器缓存，避免“加载失败”与重复请求压力
                .setCachePeriod(3600);
    }
}
