package com.instrument.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.base-dir:uploads}")
    private String uploadBaseDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射后台与前台的上传根目录
        String base = uploadBaseDir.endsWith("/") ? uploadBaseDir : uploadBaseDir + "/";
        registry.addResourceHandler("/uploads/admin/**")
                .addResourceLocations("file:" + base + "admin/")
                .setCachePeriod(3600);
        registry.addResourceHandler("/uploads/public/**")
                .addResourceLocations("file:" + base + "public/")
                .setCachePeriod(3600);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false);
    }
}