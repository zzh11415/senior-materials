package com.chuanxin.web;

import com.chuanxin.common.BizException;
import com.chuanxin.common.Result;
import com.chuanxin.common.ResultCode;
import com.chuanxin.dto.AuditDto;
import com.chuanxin.dto.CourseDto;
import com.chuanxin.entity.User;
import com.chuanxin.repository.UserRepository;
import com.chuanxin.service.AdminService;
import com.chuanxin.service.MaterialService;
import com.chuanxin.vo.AdminStatsVO;
import com.chuanxin.vo.MaterialVO;
import com.chuanxin.vo.PageResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 管理端接口（/api/admin/** 需 ROLE_ADMIN）
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminApiController {

    private final MaterialService materialService;
    private final AdminService adminService;
    private final UserRepository userRepository;

    @GetMapping("/materials")
    public Result<PageResult<MaterialVO>> materials(@RequestParam(required = false) String keyword,
                                                    @RequestParam(required = false) Integer status,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        return Result.ok(materialService.adminPage(keyword, status, page, size));
    }

    @PutMapping("/materials/{id}/audit")
    public Result<Void> audit(@PathVariable Long id,
                              @RequestBody AuditDto dto,
                              Authentication authentication) {
        materialService.audit(id, currentUserId(authentication), dto);
        return Result.ok();
    }

    @GetMapping("/stats")
    public Result<AdminStatsVO> stats() {
        return Result.ok(adminService.stats());
    }

    @PostMapping("/courses")
    public Result<Map<String, Object>> createCourse(@Valid @RequestBody CourseDto dto) {
        return Result.ok(Map.of("id", adminService.createCourse(dto)));
    }

    @PutMapping("/courses/{id}")
    public Result<Void> updateCourse(@PathVariable Long id, @Valid @RequestBody CourseDto dto) {
        adminService.updateCourse(id, dto);
        return Result.ok();
    }

    @DeleteMapping("/courses/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        adminService.deleteCourse(id);
        return Result.ok();
    }

    private Long currentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return userRepository.findByUsername(authentication.getName())
                .map(User::getId)
                .orElseThrow(() -> new BizException(ResultCode.UNAUTHORIZED));
    }
}
