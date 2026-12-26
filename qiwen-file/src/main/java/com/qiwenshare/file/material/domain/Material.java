package com.qiwenshare.file.material.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 资料
 */
@Data
@TableName("material")
public class Material {

    @TableId(value = "materialId", type = IdType.INPUT)
    private String materialId;

    private String title;

    private Long courseId;

    /** 1 笔记 2 真题 3 课件 4 经验贴 5 其他 */
    private Integer type;

    private String major;

    private String grade;

    private String description;

    /** 服务器本地相对路径，如 2026/12/xxx.pdf */
    private String filePath;

    private String fileName;

    private String extendName;

    private Long fileSize;

    private String uploaderId;

    private Integer downloadCount;

    private Integer thanksCount;

    /** 0 上架 1 已下架 */
    private Integer status;

    private String offlineReason;

    private String offlineUserId;

    private String offlineTime;

    private String createTime;

    private String updateTime;
}
