package com.qiwenshare.file.profile.service;

import com.qiwenshare.file.material.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * 邮件服务。
 * 配置了 spring.mail.host 时通过 SMTP 真实发送；
 * 没配置时是演示模式：验证码写入日志并返回给前端，方便本地演示。
 */
@Slf4j
@Service
public class MailService {

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.username:}")
    private String mailFrom;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public boolean isConfigured() {
        return StringUtils.isNotBlank(mailHost) && mailSender != null;
    }

    public void sendCode(String email, String code) {
        if (!isConfigured()) {
            log.info("[演示邮件] 收件人 {}，验证码 {}，5 分钟内有效", email, code);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            if (StringUtils.isNotBlank(mailFrom)) {
                message.setFrom(mailFrom);
            }
            message.setTo(email);
            message.setSubject("传薪 - 邮箱验证码");
            message.setText("你的验证码是：" + code + "，5 分钟内有效。如果不是你本人操作，请忽略本邮件。");
            mailSender.send(message);
            log.info("验证码邮件已发送到 {}", email);
        } catch (Exception e) {
            log.error("发送邮件失败：{}", e.getMessage());
            throw new BusinessException(500, "邮件发送失败，请检查 SMTP 配置");
        }
    }
}
