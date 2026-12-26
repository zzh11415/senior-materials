package com.chuanxin.service;

import com.chuanxin.repository.CourseRepository;
import com.chuanxin.vo.CourseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 课程查询
 */
@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;

    public List<CourseVO> list() {
        return courseRepository.findAllByOrderByIdAsc().stream().map(CourseVO::from).toList();
    }
}
