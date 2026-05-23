package com.lm.blogmanagement.config;

import com.lm.blogmanagement.interceptors.AdminInterceptor;
import com.lm.blogmanagement.interceptors.UserInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private UserInterceptor userInterceptor;

    @Autowired
    private AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        // ==========================
        // 用户端接口 → 仅普通用户可访问
        // ==========================
        registry.addInterceptor(userInterceptor)
                .addPathPatterns(
                        "/user/info",
                        "/user/update",
                        "/user/updatepwd",
                        "/comment/add",
                        "/comment/delete/**"
                )
                .excludePathPatterns(
                        "/user/register",
                        "/user/login"
                );

        // ==========================
        // 管理端接口 → 仅管理员可访问
        // ==========================
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login");
    }
}
