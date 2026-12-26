package com.chuanxin.common;

import lombok.Getter;

/**
 * 业务错误码（前端可据此弹 toast 或跳转）
 */
@Getter
public enum ResultCode {

    SUCCESS(0, "ok"),
    FAIL(1, "操作失败"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "冲突"),
    RATE_LIMITED(429, "请求过于频繁，请稍后再试"),
    SERVER_ERROR(500, "服务器内部错误"),

    // 业务错误码
    PASSWORD_MISMATCH(4001, "旧密码错误"),
    USERNAME_TAKEN(4002, "用户名已存在"),
    EMAIL_TAKEN(4003, "邮箱已被注册"),
    CODE_INVALID(4004, "验证码错误或已过期"),
    UPLOAD_INVALID(4005, "文件格式或大小不合法"),
    THANKS_REPEAT(4006, "已感谢过"),
    EMAIL_NOT_BOUND(4007, "该邮箱没有关联账号"),
    POST_DELETE_FORBIDDEN(4008, "只能删除自己的帖子"),
    MATERIAL_NOT_FOUND(4041, "资料不存在"),
    POST_NOT_FOUND(4042, "帖子不存在"),
    USER_NOT_FOUND(4043, "用户不存在"),
    COURSE_NOT_FOUND(4044, "课程不存在"),
    COURSE_IN_USE(4045, "课程下存在资料，不能删除"),
    FILE_NOT_FOUND(4046, "文件不存在");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
