package com.chuanxin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 用户表（表名 users，避免与 MySQL 关键字/系统表混淆）
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {

    /** 管理员 */
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    /** 普通注册用户（默认） */
    public static final String ROLE_USER = "ROLE_USER";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    /** 角色：ROLE_ADMIN / ROLE_USER */
    @Column(length = 20)
    private String role = ROLE_USER;

    /** 头像 URL（七牛云或本地 /uploads/**） */
    @Column(length = 500)
    private String avatar;

    /** 邮箱（选填；可用于登录/找回密码） */
    @Column(length = 100, unique = true)
    private String email;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(this.role);
    }
}
