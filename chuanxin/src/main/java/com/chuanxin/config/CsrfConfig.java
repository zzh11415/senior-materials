package com.chuanxin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

/**
 * CSRF Token 存 Cookie（XSRF-TOKEN），前端读取后放 X-XSRF-TOKEN 头。
 * 单独成类，避免 SecurityConfig 与 LoginSuccessHandler 循环依赖。
 */
@Configuration
public class CsrfConfig {

    @Bean
    public CookieCsrfTokenRepository csrfTokenRepository() {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookiePath("/");
        return repository;
    }
}
