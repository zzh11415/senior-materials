package com.chuanxin.dto;

import lombok.Data;

/**
 * 作者修改资料：仅允许修改这些字段，null 表示不修改
 */
@Data
public class MaterialUpdateDto {

    private String title;

    private Long courseId;

    private Integer type;

    private String major;

    private String grade;

    private String description;
}
