package com.chuanxin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改个人信息
 */
@Data
public class ProfileUpdateDto {

    @Email(message = "邮箱格式不正确")
    private String email;
}
