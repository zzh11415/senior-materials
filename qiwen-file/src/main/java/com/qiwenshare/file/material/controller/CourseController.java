package com.qiwenshare.file.material.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.file.material.service.CourseService;
import com.qiwenshare.file.material.vo.CourseTreeVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 课程分类（公开接口）
 */
@RestController
@RequestMapping("/course")
public class CourseController {

    @Resource
    private CourseService courseService;

    @GetMapping("/list")
    public RestResult<CourseTreeVO> list() {
        List<CourseTreeVO> tree = courseService.tree();
        return RestResult.success().dataList(tree, tree.size());
    }
}
