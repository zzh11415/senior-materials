package com.chuanxin.config;

import com.chuanxin.service.LoginAttemptService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 登录失败：累计失败次数；账号锁定或密码错误都返回 JSON
 */
@Component
@RequiredArgsConstructor
public class LoginFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private final LoginAttemptService loginAttemptService;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        String username = request.getParameter("username");
        // LockedException 从 UserDetailsService 抛出时会被 Spring 包装成 InternalAuthenticationServiceException
        boolean locked = exception instanceof LockedException || exception.getCause() instanceof LockedException;
        if (username != null) {
            if (locked) {
                long seconds = loginAttemptService.remainingLockSeconds(username);
                writeJson(response, 429, "账号已锁定，请 " + seconds + " 秒后再试");
                return;
            }
            loginAttemptService.recordFailure(username);
        }
        writeJson(response, 401, "用户名或密码错误");
    }

    private void writeJson(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + message + "\"}");
    }
}
