package com.qiwenshare.file.profile.dto;

import lombok.Data;

/**
 * 通过邮箱验证码重置密码
 */
@Data
public class ResetPasswordDTO {
    private String email;
    private String code;
    private String newPassword;
}
