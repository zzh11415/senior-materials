package com.qiwenshare.file.material.vo;

import lombok.Data;

/**
 * 课程资料量统计（SQL 聚合结果）
 */
@Data
public class CourseStatVO {
    private String courseName;
    private Long total;
}
