package com.example.framework.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * Web MVC配置类
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * 配置视图控制器，将/swagger-ui/index.html重定向到自定义页面
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 访问根路径时重定向到自定义Swagger页面
        registry.addRedirectViewController("/", "/custom-swagger.html");
        
        // 访问swagger-ui时重定向到自定义页面
        registry.addRedirectViewController("/swagger-ui.html", "/custom-swagger.html");
        registry.addRedirectViewController("/swagger-ui/index.html", "/custom-swagger.html");
    }

    /**
     * 配置静态资源处理
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource requestedResource = location.createRelative(resourcePath);
                        return requestedResource.exists() && requestedResource.isReadable() 
                                ? requestedResource 
                                : new ClassPathResource("/static/custom-swagger.html");
                    }
                });
    }
}
