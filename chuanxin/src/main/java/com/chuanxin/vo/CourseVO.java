package com.chuanxin.vo;

import com.chuanxin.entity.Course;
import lombok.Data;

/**
 * 课程信息
 */
@Data
public class CourseVO {

    private Long id;
    private String semester;
    private String courseName;

    public static CourseVO from(Course course) {
        CourseVO vo = new CourseVO();
        vo.setId(course.getId());
        vo.setSemester(course.getSemester());
        vo.setCourseName(course.getCourseName());
        return vo;
    }
}
