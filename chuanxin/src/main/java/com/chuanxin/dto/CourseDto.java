package com.chuanxin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 课程新增 / 修改
 */
@Data
public class CourseDto {

    @NotBlank(message = "学期不能为空")
    @Size(max = 20, message = "学期最多 20 字")
    private String semester;

    @NotBlank(message = "课程名称不能为空")
    @Size(max = 50, message = "课程名称最多 50 字")
    private String courseName;
}
