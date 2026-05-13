package com.hanhbao.cms.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Đường dẫn tuyệt đối đến thư mục uploads
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:D:/Download/cms/cms/uploads/")
                .setCachePeriod(3600);
    }
}