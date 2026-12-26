package com.chuanxin.config;

import com.chuanxin.entity.User;
import com.chuanxin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 初始化数据：没有管理员时按配置创建管理员账号
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.init-password:}")
    private String initPassword;

    @Override
    public void run(String... args) {
        if (userRepository.countByRole(User.ROLE_ADMIN) > 0) {
            return;
        }
        if (initPassword == null || initPassword.isBlank()) {
            log.warn("未配置管理员初始密码（ADMIN_INIT_PASSWORD），跳过管理员初始化");
            return;
        }
        User admin = new User(adminUsername, passwordEncoder.encode(initPassword), User.ROLE_ADMIN);
        userRepository.save(admin);
        log.info("已初始化管理员账号：{}", adminUsername);
    }
}
