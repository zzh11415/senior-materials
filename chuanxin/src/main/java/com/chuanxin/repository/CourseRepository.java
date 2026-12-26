package com.chuanxin.repository;

import com.chuanxin.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findAllByOrderByIdAsc();

    boolean existsBySemesterAndCourseName(String semester, String courseName);
}
