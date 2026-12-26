package com.chuanxin.web;

import com.chuanxin.common.Result;
import com.chuanxin.service.CourseService;
import com.chuanxin.vo.CourseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 课程接口（公开）
 */
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseApiController {

    private final CourseService courseService;

    @GetMapping
    public Result<List<CourseVO>> list() {
        return Result.ok(courseService.list());
    }
}
