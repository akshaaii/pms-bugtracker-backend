package com.cse.bugtracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/bug_tracker/api/**")
                // TODO: replace with the real deployed frontend URL before going live -
                // wildcard origins are fine for local dev only.
                // allowCredentials(true) is REQUIRED here because the session
                // cookie (JSESSIONID) must travel with every request for
                // SessionService to recognize the logged-in user. Without this,
                // the browser will silently drop the cookie on cross-origin calls.
                .allowedOrigins("http://localhost:5173", "http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
