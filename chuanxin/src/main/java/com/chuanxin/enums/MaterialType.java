package com.chuanxin.enums;

import lombok.Getter;

/**
 * 资料类型（对应 material.type TINYINT）
 */
@Getter
public enum MaterialType {

    NOTE(1, "笔记"),
    EXAM(2, "真题"),
    COURSEWARE(3, "课件"),
    EXPERIENCE(4, "经验贴"),
    OTHER(5, "其他");

    private final Integer code;
    private final String desc;

    MaterialType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static MaterialType of(Integer code) {
        if (code != null) {
            for (MaterialType type : values()) {
                if (type.code.equals(code)) {
                    return type;
                }
            }
        }
        return OTHER;
    }
}
