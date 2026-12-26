package com.qiwenshare.file.profile.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 邮箱验证码（找回密码 / 绑定邮箱）
 */
@Data
@TableName("email_code")
public class EmailCode {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String email;

    private String code;

    /** reset / bind */
    private String scene;

    /** 过期时间戳（毫秒） */
    private Long expireTime;

    private Integer used;

    private String createTime;
}
