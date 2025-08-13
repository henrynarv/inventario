package com.henrynar.inventoryManagementSystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    //Registrar el "handler" para servir los archivos estaticos
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry){
        registry
                .addResourceHandler("/product-image/**")
                //.addResourceLocations("classpath:/product-images/")
                .addResourceLocations("file:" + System.getProperty("user.dir")+"/product-image/");
    }
}
