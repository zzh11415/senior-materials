package com.chuanxin.service;

import com.chuanxin.common.BizException;
import com.chuanxin.common.ResultCode;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

/**
 * 邮件服务（SMTP 验证码）
 * - 6 位数字验证码，Caffeine 缓存 5 分钟过期，一次性使用
 * - 同一邮箱 60 秒防重发
 * - MAIL_ENABLED=false 时优雅降级：验证码打印控制台并返回给前端（开发模式）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromUser;

    @Value("${app.mail.enabled:false}")
    private boolean enabled;

    @Value("${app.mail.from-name:传薪}")
    private String fromName;

    private final Cache<String, String> codeCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(5))
            .maximumSize(500)
            .build();

    private final Cache<String, Long> cooldownCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(2))
            .maximumSize(500)
            .build();

    private static final SecureRandom RANDOM = new SecureRandom();

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * 发送验证码
     *
     * @return 开发模式（未配置 SMTP 或未开启）返回验证码供前端显示；真实发送成功返回 null
     */
    public String sendCode(String email) {
        Long last = cooldownCache.getIfPresent(email);
        long now = System.currentTimeMillis() / 1000;
        if (last != null && now - last < 60) {
            throw new BizException(ResultCode.RATE_LIMITED, "发送太频繁，请 60 秒后再试");
        }
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        cooldownCache.put(email, now);

        if (!enabled || fromUser == null || fromUser.isBlank()) {
            codeCache.put(email, code);
            log.info("[邮件] 未配置 SMTP（开发模式），email={} code={}", email, code);
            return code;
        }
        try {
            var msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, false, "UTF-8");
            helper.setFrom(fromUser, fromName);
            helper.setTo(email);
            helper.setSubject("【" + fromName + "】邮箱验证码");
            helper.setText(buildHtml(code), true);
            mailSender.send(msg);
        } catch (Exception e) {
            log.error("[邮件] 发送失败: {}", e.toString());
            throw new BizException(ResultCode.FAIL, "邮件发送失败，请稍后再试");
        }
        codeCache.put(email, code);
        log.info("[邮件] 验证码已发送 -> {}", email);
        return null;
    }

    /** 校验并消费验证码（一次性） */
    public boolean verifyCode(String email, String code) {
        if (code == null || code.isBlank()) {
            return false;
        }
        String saved = codeCache.getIfPresent(email);
        if (saved != null && saved.equals(code.trim())) {
            codeCache.invalidate(email);
            return true;
        }
        return false;
    }

    private String buildHtml(String code) {
        return "<div style=\"max-width:520px;margin:0 auto;padding:24px;font-family:sans-serif;\">"
                + "<h2 style=\"color:#e2566a;margin:0 0 8px;\">" + fromName + "</h2>"
                + "<p style=\"color:#555;\">你好！你的验证码为：</p>"
                + "<p style=\"font-size:30px;font-weight:bold;letter-spacing:8px;color:#222;margin:16px 0;\">"
                + code + "</p>"
                + "<p style=\"color:#999;font-size:13px;\">验证码 5 分钟内有效。若非本人操作，请忽略本邮件。</p>"
                + "</div>";
    }
}
