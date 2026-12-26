package com.qiwenshare.file.material.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.material.domain.Course;
import com.qiwenshare.file.material.domain.Material;
import com.qiwenshare.file.material.dto.CourseDTO;
import com.qiwenshare.file.material.exception.BusinessException;
import com.qiwenshare.file.material.mapper.CourseMapper;
import com.qiwenshare.file.material.mapper.MaterialMapper;
import com.qiwenshare.file.material.vo.CourseTreeVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程分类：学期 -> 课程（C03）
 */
@Service
public class CourseService extends ServiceImpl<CourseMapper, Course> {

    @Resource
    private CourseMapper courseMapper;
    @Resource
    private MaterialMapper materialMapper;

    public List<CourseTreeVO> tree() {
        List<Course> list = courseMapper.selectList(new LambdaQueryWrapper<Course>().orderByAsc(Course::getCourseId));
        Map<String, List<Course>> grouped = new LinkedHashMap<>();
        for (Course course : list) {
            grouped.computeIfAbsent(course.getSemester(), k -> new ArrayList<>()).add(course);
        }
        List<CourseTreeVO> result = new ArrayList<>();
        for (Map.Entry<String, List<Course>> entry : grouped.entrySet()) {
            result.add(new CourseTreeVO(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public Course create(CourseDTO dto) {
        validate(dto);
        Long count = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getSemester, dto.getSemester().trim())
                .eq(Course::getCourseName, dto.getCourseName().trim()));
        if (count != null && count > 0) {
            throw BusinessException.conflict("该学期下已存在同名课程");
        }
        Course course = new Course();
        course.setSemester(dto.getSemester().trim());
        course.setCourseName(dto.getCourseName().trim());
        course.setCreateTime(DateUtil.getCurrentTime());
        save(course);
        return course;
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long courseId, CourseDTO dto) {
        validate(dto);
        Course course = getById(courseId);
        if (course == null) {
            throw BusinessException.notFound("课程不存在");
        }
        course.setSemester(dto.getSemester().trim());
        course.setCourseName(dto.getCourseName().trim());
        updateById(course);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long courseId) {
        if (getById(courseId) == null) {
            throw BusinessException.notFound("课程不存在");
        }
        Long used = materialMapper.selectCount(new LambdaQueryWrapper<Material>().eq(Material::getCourseId, courseId));
        if (used != null && used > 0) {
            throw BusinessException.conflict("该课程下还有资料，不能删除");
        }
        removeById(courseId);
    }

    private void validate(CourseDTO dto) {
        if (dto == null || StringUtils.isBlank(dto.getSemester()) || StringUtils.isBlank(dto.getCourseName())) {
            throw BusinessException.badRequest("学期和课程名不能为空");
        }
        if (dto.getSemester().length() > 20 || dto.getCourseName().length() > 50) {
            throw BusinessException.badRequest("学期或课程名过长");
        }
    }
}
