package com.salon.common.config;

import com.salon.common.interceptor.JwtInterceptor;
import com.salon.common.interceptor.RoleInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：跨域 + JWT 登录拦截器 + 角色权限拦截器
 * 拦截器顺序：JwtInterceptor 先（填 UserContext） → RoleInterceptor 后（校验角色）
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Autowired
    private RoleInterceptor roleInterceptor;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 上传文件通过本地临时目录对外暴露
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadDir = "file:" + System.getProperty("java.io.tmpdir") + "salon-uploads/";
        registry.addResourceHandler("/uploads/**").addResourceLocations(uploadDir);
    }

    /**
     * 公开白名单：这些接口不需要登录也能访问
     * RoleInterceptor 也需要用同一份白名单（没登录就不会有 @RequireRole 要校验）
     */
    private static final String[] PUBLIC_EXCLUDES = {
            "/auth/**",
            "/stylists",
            "/stylists/{id}",
            "/portfolios/**",
            "/services/**",
            "/categories/**",
            "/reviews/stylist/**",
            "/search/**",
            "/recommend/hot",
            "/images/**",
            "/uploads/**",
            "/",
            "/index.html",
            "/assets/**",
            "/doc.html",
            "/webjars/**",
            "/v3/api-docs/**",
            "/swagger-resources/**",
            "/favicon.ico",
            "/ws/**"
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1) 登录拦截器 —— 先执行，填 UserContext
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(PUBLIC_EXCLUDES)
                .order(1);

        // 2) 角色权限拦截器 —— 后执行，依赖 UserContext
        registry.addInterceptor(roleInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(PUBLIC_EXCLUDES)
                .order(2);
    }
}
