package com.chuanxin.web;

import com.chuanxin.common.BizException;
import com.chuanxin.common.Result;
import com.chuanxin.common.ResultCode;
import com.chuanxin.dto.RegisterDto;
import com.chuanxin.entity.User;
import com.chuanxin.repository.UserRepository;
import com.chuanxin.service.FileStorageService;
import com.chuanxin.service.MailService;
import com.chuanxin.util.RateLimiter;
import com.chuanxin.util.WebUtil;
import com.chuanxin.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证 API（Vue 前端）
 * - GET  /api/me              当前登录用户
 * - POST /api/auth/register   JSON 注册
 * - POST /api/auth/email-code 发送邮箱验证码
 * - 登录继续用 Spring Security formLogin（POST /login）
 * - 退出 POST /api/auth/logout
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthApiController {

    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;
    private final FileStorageService fileStorageService;

    /** 是否位于可信反向代理之后（决定是否读取 X-Forwarded-For） */
    @Value("${app.trust-proxy:false}")
    private boolean trustProxy;

    /** 发送注册验证码（每 IP 每小时最多 10 次） */
    @PostMapping("/auth/email-code")
    public Result<Map<String, Object>> sendEmailCode(@RequestBody Map<String, String> body,
                                                     HttpServletRequest request) {
        RateLimiter.checkLimit("email-code:" + clientIp(request), 10, 3600);
        String email = body.getOrDefault("email", "").trim();
        String scene = body.getOrDefault("scene", "register");
        if (!email.matches(EMAIL_REGEX)) {
            throw new BizException(ResultCode.BAD_REQUEST, "邮箱格式不正确");
        }
        if ("reset".equals(scene)) {
            // 找回密码：邮箱必须已绑定账号
            if (!userRepository.existsByEmail(email)) {
                throw new BizException(ResultCode.EMAIL_NOT_BOUND);
            }
        } else if (userRepository.existsByEmail(email)) {
            throw new BizException(ResultCode.EMAIL_TAKEN);
        }
        String devCode = mailService.sendCode(email);
        Map<String, Object> data = new HashMap<>();
        data.put("devCode", devCode);
        return Result.ok(devCode != null ? "开发模式：验证码见提示" : "验证码已发送，请查收邮件", data);
    }

    /** 当前用户（未登录返回 code=401） */
    @GetMapping("/me")
    public Result<UserVO> me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return Result.fail(ResultCode.UNAUTHORIZED);
        }
        return userRepository.findByUsername(auth.getName())
                .map(u -> Result.ok(UserVO.from(u, avatarUrl(u.getAvatar()))))
                .orElse(Result.fail(ResultCode.UNAUTHORIZED));
    }

    /** 邮箱验证码重置密码 */
    @PostMapping("/auth/reset-password")
    public Result<Void> resetPassword(@Valid @RequestBody com.chuanxin.dto.ResetPasswordDto dto,
                                      HttpServletRequest request) {
        RateLimiter.checkLimit("reset-password:" + clientIp(request), 10, 3600);
        if (!mailService.verifyCode(dto.getEmail(), dto.getCode())) {
            throw new BizException(ResultCode.CODE_INVALID);
        }
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new BizException(ResultCode.EMAIL_NOT_BOUND));
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
        return Result.ok();
    }

    /** JSON 注册（默认 ROLE_USER） */
    @PostMapping("/auth/register")
    public Result<Void> register(@Valid @RequestBody RegisterDto dto,
                                 HttpServletRequest request) {
        // 防机器人：每 IP 每小时最多 5 次
        RateLimiter.checkLimit("register:" + clientIp(request), 5, 3600);

        String username = dto.getUsername().trim();
        if (userRepository.existsByUsername(username)) {
            throw new BizException(ResultCode.USERNAME_TAKEN);
        }
        // 防止用户名与「他人邮箱」相同，导致登录查询歧义
        if (userRepository.existsByEmail(username)) {
            throw new BizException(ResultCode.FAIL, "用户名不能与其他用户的邮箱相同");
        }
        String email = dto.getEmail() == null || dto.getEmail().isBlank() ? null : dto.getEmail().trim();
        if (email != null) {
            if (userRepository.existsByEmail(email)) {
                throw new BizException(ResultCode.EMAIL_TAKEN);
            }
            if (userRepository.existsByUsername(email)) {
                throw new BizException(ResultCode.FAIL, "邮箱不能与其他用户的用户名相同");
            }
        }
        // 开启邮箱验证时：邮箱必填 + 验证码正确
        if (mailService.isEnabled()) {
            if (email == null) {
                throw new BizException(ResultCode.FAIL, "当前已开启邮箱验证，注册必须填写邮箱");
            }
            if (!mailService.verifyCode(email, dto.getEmailCode())) {
                throw new BizException(ResultCode.CODE_INVALID);
            }
        }
        User user = new User(username, passwordEncoder.encode(dto.getPassword()), User.ROLE_USER);
        user.setEmail(email);
        userRepository.save(user);
        return Result.ok("注册成功，请登录", null);
    }

    /** 数据库存的是存储标识，返回给前端要换成可直接访问的 URL */
    private String avatarUrl(String storedPath) {
        return storedPath == null || storedPath.isBlank() ? null : fileStorageService.publicUrl(storedPath);
    }

    private String clientIp(HttpServletRequest request) {
        return WebUtil.getClientIp(request, trustProxy);
    }
}
