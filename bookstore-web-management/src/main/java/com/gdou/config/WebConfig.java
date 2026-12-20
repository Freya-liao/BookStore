package com.gdou.config;

import com.gdou.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置：注册 JWT 拦截器 + 允许跨域（前后端分离必需）
 */
@Configuration
// 相当于 XML 里的 <beans>，Spring 启动时加载
public class WebConfig implements WebMvcConfigurer {
    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)// 注册：让拦截器生效
                .addPathPatterns("/**")// 拦截所有请求（/** = 所有路径）
                .excludePathPatterns("/error");// 排除错误页（避免死循环）
    }
    // 允许跨域：双击 HTML（file://）或 IDEA（63342）打开时都能请求到后端
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")   // 允许所有来源，包括 file:// 的 null
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)        // 允许带 token
                .maxAge(3600);
    }
}
