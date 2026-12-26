package com.qiwenshare.file.profile.dto;

import lombok.Data;

/**
 * 发送邮箱验证码
 */
@Data
public class EmailCodeDTO {
    private String email;
    /** reset 找回密码 / bind 绑定邮箱 */
    private String scene;
}
