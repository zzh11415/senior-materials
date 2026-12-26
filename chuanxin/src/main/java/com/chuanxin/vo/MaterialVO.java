package com.chuanxin.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资料列表 / 详情
 */
@Data
public class MaterialVO {

    private Long id;
    private String title;
    private Long courseId;
    private String courseName;
    private Integer type;
    private String typeName;
    private String major;
    private String grade;
    private String description;
    private String fileName;
    private String extendName;
    private Long fileSize;
    private Long uploaderId;
    private String uploaderName;
    private Integer downloadCount;
    private Integer thanksCount;
    private Integer status;
    private String offlineReason;
    private LocalDateTime createdAt;
}
