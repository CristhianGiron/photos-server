package com.gallery.photos;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*, https://gironpics.netlify.app") // Permite cualquier origen
                .allowedMethods("*")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}

