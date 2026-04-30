package com.vlee.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WelcomeRedirectConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/updatepack").setViewName("forward:/updatepack/index.html");
        registry.addViewController("/updatepack/").setViewName("forward:/updatepack/index.html");
        registry.setOrder(Ordered.HIGHEST_PRECEDENCE);
    }
}
