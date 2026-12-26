package com.qiwenshare.file.material.vo;

import com.qiwenshare.file.material.domain.Course;
import lombok.Data;

import java.util.List;

/**
 * 课程树：一个学期下挂若干课程
 */
@Data
public class CourseTreeVO {
    private String semester;
    private List<Course> courses;

    public CourseTreeVO(String semester, List<Course> courses) {
        this.semester = semester;
        this.courses = courses;
    }
}
