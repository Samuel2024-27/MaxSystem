package com.MaxSystem.MaxSystem.Seguridad;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<LoginRateLimitFilter> loggingFilter(){
        FilterRegistrationBean<LoginRateLimitFilter> registrationBean = new FilterRegistrationBean<>();

        registrationBean.setFilter(new LoginRateLimitFilter());
        registrationBean.addUrlPatterns("/api/auth/login"); // solo protege login
        registrationBean.setOrder(1); // prioridad

        return registrationBean;
    }
}

