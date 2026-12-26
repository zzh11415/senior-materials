package com.qiwenshare.file.material.vo;

import lombok.Data;

/**
 * 资料列表卡片
 */
@Data
public class MaterialListVO {
    private String materialId;
    private String title;
    private Long courseId;
    private String courseName;
    private Integer type;
    private String typeName;
    private String major;
    private String grade;
    private String uploaderId;
    private String uploaderName;
    private Integer downloadCount;
    private Integer thanksCount;
    private Long commentCount;
    private String fileName;
    private String extendName;
    private Long fileSize;
    private String createTime;
    private Integer status;
    private String offlineReason;
}
