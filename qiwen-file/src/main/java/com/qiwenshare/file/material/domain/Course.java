package com.qiwenshare.file.material.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 课程分类（C03：学期 -> 课程）
 */
@Data
@TableName("course")
public class Course {

    @TableId(value = "courseId", type = IdType.AUTO)
    private Long courseId;

    private String semester;

    private String courseName;

    private String createTime;
}
