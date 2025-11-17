package org.example.newsweb.config;

import jakarta.annotation.Resource;
import org.example.newsweb.interceptors.LoginInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Resource
    private LoginInterceptor loginInterceptor;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //拦截器排除登录注册两个路径
        registry.addInterceptor(loginInterceptor).excludePathPatterns("/user/login","/user/registry","/user/number");
    }
}
