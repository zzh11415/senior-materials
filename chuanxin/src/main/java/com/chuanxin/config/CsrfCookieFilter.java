package com.chuanxin.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * CSRF Cookie 过滤器（Spring Security 6 SPA 标准方案）
 * 强制在每次请求时生成 CsrfToken 并写入 XSRF-TOKEN Cookie，
 * 前端 JS 从 Cookie 读取后放到 X-XSRF-TOKEN 请求头。
 */
public class CsrfCookieFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    jakarta.servlet.FilterChain filterChain) throws jakarta.servlet.ServletException, IOException {
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            // 触发 token 加载，CookieCsrfTokenRepository 才会把 XSRF-TOKEN 写入 Cookie
            csrfToken.getToken();
        }
        filterChain.doFilter(request, response);
    }
}
