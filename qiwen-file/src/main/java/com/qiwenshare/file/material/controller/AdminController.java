package com.qiwenshare.file.material.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.file.material.domain.Course;
import com.qiwenshare.file.material.dto.AuditDTO;
import com.qiwenshare.file.material.dto.CourseDTO;
import com.qiwenshare.file.material.exception.BusinessException;
import com.qiwenshare.file.material.service.CourseService;
import com.qiwenshare.file.material.service.MaterialService;
import com.qiwenshare.file.material.service.StatsService;
import com.qiwenshare.file.material.util.ChuanxinUserUtil;
import com.qiwenshare.file.material.vo.MaterialListVO;
import com.qiwenshare.file.material.vo.StatsVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 管理端接口：资料审核、课程维护、数据概览
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Resource
    private ChuanxinUserUtil userUtil;
    @Resource
    private MaterialService materialService;
    @Resource
    private CourseService courseService;
    @Resource
    private StatsService statsService;

    @GetMapping("/material/list")
    public RestResult<MaterialListVO> materialList(HttpServletRequest request,
                                                   @RequestParam(value = "keyword", required = false) String keyword,
                                                   @RequestParam(value = "status", required = false) Integer status,
                                                   @RequestParam(value = "currentPage", defaultValue = "1") long currentPage,
                                                   @RequestParam(value = "pageCount", defaultValue = "10") long pageCount) {
        userUtil.requireAdmin(request);
        return materialService.adminList(keyword, status, currentPage, pageCount);
    }

    @PutMapping("/material/audit")
    public RestResult<Object> audit(@RequestBody AuditDTO dto, HttpServletRequest request) {
        String adminId = userUtil.requireAdmin(request);
        if (dto == null || StringUtils.isBlank(dto.getMaterialId())) {
            throw BusinessException.badRequest("参数错误");
        }
        if (dto.getStatus() == null || (dto.getStatus() != 0 && dto.getStatus() != 1)) {
            throw BusinessException.badRequest("状态只能是 0 或 1");
        }
        if (dto.getStatus() == 1 && StringUtils.isBlank(dto.getReason())) {
            throw BusinessException.badRequest("下架必须填写原因");
        }
        materialService.setStatus(dto.getMaterialId(), dto.getStatus(), dto.getReason(), adminId, true);
        return RestResult.success().message("操作成功");
    }

    @GetMapping("/stats")
    public RestResult<StatsVO> stats(HttpServletRequest request) {
        userUtil.requireAdmin(request);
        return RestResult.success().data(statsService.stats());
    }

    @PostMapping("/course")
    public RestResult<Course> createCourse(@RequestBody CourseDTO dto, HttpServletRequest request) {
        userUtil.requireAdmin(request);
        return RestResult.success().data(courseService.create(dto));
    }

    @PutMapping("/course/{courseId}")
    public RestResult<Object> updateCourse(@PathVariable("courseId") Long courseId,
                                           @RequestBody CourseDTO dto,
                                           HttpServletRequest request) {
        userUtil.requireAdmin(request);
        courseService.update(courseId, dto);
        return RestResult.success().message("修改成功");
    }

    @DeleteMapping("/course/{courseId}")
    public RestResult<Object> deleteCourse(@PathVariable("courseId") Long courseId,
                                           HttpServletRequest request) {
        userUtil.requireAdmin(request);
        courseService.delete(courseId);
        return RestResult.success().message("删除成功");
    }
}
