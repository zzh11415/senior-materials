package com.chuanxin.enums;

import lombok.Getter;

/**
 * 资料状态（对应 material.status TINYINT）
 */
@Getter
public enum MaterialStatus {

    ONLINE(0, "上架"),
    OFFLINE(1, "已下架");

    private final Integer code;
    private final String desc;

    MaterialStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
