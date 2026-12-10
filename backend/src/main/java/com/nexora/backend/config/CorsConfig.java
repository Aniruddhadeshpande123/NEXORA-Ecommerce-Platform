package com.nexora.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS = Cross-Origin Resource Sharing.
 *
 * The React app runs on http://localhost:5173 and this API on
 * http://localhost:8080. Different port = different "origin". For safety,
 * browsers BLOCK such requests unless the server says they are allowed.
 * This class tells the browser: "requests from the React app are OK".
 *
 * (Postman is not a browser, so CORS never affects Postman tests.)
 *
 * @Configuration marks a class that holds Spring settings. Spring calls
 * addCorsMappings() at startup because we implement WebMvcConfigurer.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")                       // all our API URLs
                .allowedOriginPatterns("http://localhost:*")  // the Vite React dev server (any port: 5173, 5174...)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);                                 // browser may cache this answer for 1 hour
    }
}
