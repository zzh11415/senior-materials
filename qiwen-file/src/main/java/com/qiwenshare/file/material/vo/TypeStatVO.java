package com.qiwenshare.file.material.vo;

import lombok.Data;

/**
 * 资料类型占比（SQL 聚合结果）
 */
@Data
public class TypeStatVO {
    private Integer type;
    private String typeName;
    private Long total;
}
