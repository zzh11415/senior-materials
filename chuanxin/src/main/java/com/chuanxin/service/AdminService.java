package com.chuanxin.service;

import com.chuanxin.common.BizException;
import com.chuanxin.common.ResultCode;
import com.chuanxin.dto.CourseDto;
import com.chuanxin.entity.Course;
import com.chuanxin.enums.MaterialType;
import com.chuanxin.repository.CourseRepository;
import com.chuanxin.repository.MaterialRepository;
import com.chuanxin.repository.ThanksRecordRepository;
import com.chuanxin.repository.UserRepository;
import com.chuanxin.vo.AdminStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端业务：统计聚合、课程维护
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final MaterialRepository materialRepository;
    private final CourseRepository courseRepository;
    private final ThanksRecordRepository thanksRecordRepository;

    /** 统计全部由数据库聚合查询完成，不在 Java 中遍历资料 */
    public AdminStatsVO stats() {
        AdminStatsVO vo = new AdminStatsVO();
        vo.setUserCount(userRepository.count());
        vo.setMaterialCount(materialRepository.count());
        vo.setDownloadTotal(materialRepository.sumDownloadCount());
        vo.setThanksTotal(thanksRecordRepository.count());

        List<Object[]> courseRows = materialRepository.top3CourseByMaterialCount();
        List<Long> courseIds = new ArrayList<>();
        for (Object[] row : courseRows) {
            courseIds.add(((Number) row[0]).longValue());
        }
        Map<Long, String> courseNames = new HashMap<>();
        for (Course course : courseRepository.findAllById(courseIds)) {
            courseNames.put(course.getId(), course.getCourseName());
        }
        for (Object[] row : courseRows) {
            Long courseId = ((Number) row[0]).longValue();
            long count = ((Number) row[1]).longValue();
            vo.getCourseTop3().add(new AdminStatsVO.CourseStat(courseId, courseNames.get(courseId), count));
        }

        for (Object[] row : materialRepository.countGroupByType()) {
            Integer type = ((Number) row[0]).intValue();
            long count = ((Number) row[1]).longValue();
            vo.getTypeDistribution().add(new AdminStatsVO.TypeStat(type, MaterialType.of(type).getDesc(), count));
        }
        return vo;
    }

    // ---------------------------------------------------------------- 课程维护

    @Transactional(rollbackFor = Exception.class)
    public Long createCourse(CourseDto dto) {
        String semester = dto.getSemester().trim();
        String courseName = dto.getCourseName().trim();
        if (courseRepository.existsBySemesterAndCourseName(semester, courseName)) {
            throw new BizException(ResultCode.CONFLICT, "课程已存在");
        }
        Course course = new Course(semester, courseName);
        courseRepository.save(course);
        return course.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateCourse(Long id, CourseDto dto) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new BizException(ResultCode.COURSE_NOT_FOUND));
        String semester = dto.getSemester().trim();
        String courseName = dto.getCourseName().trim();
        if ((!course.getSemester().equals(semester) || !course.getCourseName().equals(courseName))
                && courseRepository.existsBySemesterAndCourseName(semester, courseName)) {
            throw new BizException(ResultCode.CONFLICT, "课程已存在");
        }
        course.setSemester(semester);
        course.setCourseName(courseName);
        courseRepository.save(course);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new BizException(ResultCode.COURSE_NOT_FOUND);
        }
        if (materialRepository.countByCourseId(id) > 0) {
            throw new BizException(ResultCode.COURSE_IN_USE);
        }
        courseRepository.deleteById(id);
    }
}
