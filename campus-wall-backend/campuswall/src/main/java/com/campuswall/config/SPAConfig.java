package com.campuswall.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SPAConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 所有非 API 和非静态资源路径都回退到 index.html（支持 Vue Router Hash 模式）
        registry.addViewController("/{spring:[a-zA-Z0-9\\-]+}").setViewName("forward:/index.html");
    }
}
