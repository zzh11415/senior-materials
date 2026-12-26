package com.chuanxin.web;

import com.chuanxin.common.BizException;
import com.chuanxin.common.Result;
import com.chuanxin.common.ResultCode;
import com.chuanxin.dto.MaterialUpdateDto;
import com.chuanxin.entity.User;
import com.chuanxin.repository.UserRepository;
import com.chuanxin.service.MaterialService;
import com.chuanxin.service.ThanksService;
import com.chuanxin.vo.MaterialVO;
import com.chuanxin.vo.PageResult;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 资料接口
 * - 列表 / 详情 / 预览：公开
 * - 上传 / 下载：需登录
 */
@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialApiController {

    private final MaterialService materialService;
    private final ThanksService thanksService;
    private final UserRepository userRepository;

    @GetMapping
    public Result<PageResult<MaterialVO>> page(@RequestParam(required = false) Long courseId,
                                               @RequestParam(required = false) Integer type,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return Result.ok(materialService.page(courseId, type, keyword, page, size));
    }

    @GetMapping("/{id}")
    public Result<MaterialVO> detail(@PathVariable Long id) {
        return Result.ok(materialService.detail(id));
    }

    /** 创新功能 C02 热门榜：公开接口，按热度加权取 Top N */
    @GetMapping("/hot")
    public Result<List<MaterialVO>> hot(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok(materialService.hot(limit));
    }

    @GetMapping("/{id}/preview")
    public void preview(@PathVariable Long id, HttpServletResponse response) {
        materialService.preview(id, response);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                             @RequestParam String title,
                                             @RequestParam Long courseId,
                                             @RequestParam(defaultValue = "5") Integer type,
                                             @RequestParam(required = false) String major,
                                             @RequestParam(required = false) String grade,
                                             @RequestParam(required = false) String description,
                                             Authentication authentication) {
        Long userId = currentUserId(authentication);
        Long id = materialService.upload(file, title, courseId, type, major, grade, description, userId);
        return Result.ok(Map.of("id", id));
    }

    @GetMapping("/{id}/download")
    public void download(@PathVariable Long id, Authentication authentication, HttpServletResponse response) {
        materialService.download(id, currentUserId(authentication), response);
    }

    /** 感谢资料（需登录，重复感谢返回 THANKS_REPEAT） */
    @PostMapping("/{id}/thanks")
    public Result<Map<String, Object>> thanks(@PathVariable Long id, Authentication authentication) {
        int thanksCount = thanksService.thank(id, currentUserId(authentication));
        return Result.ok(Map.of("thanksCount", thanksCount));
    }

    /** 作者修改自己的资料 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
                               @RequestBody MaterialUpdateDto dto,
                               Authentication authentication) {
        materialService.update(id, currentUserId(authentication), dto);
        return Result.ok();
    }

    /** 作者下架自己的资料 */
    @PutMapping("/{id}/offline")
    public Result<Void> offline(@PathVariable Long id, Authentication authentication) {
        materialService.offline(id, currentUserId(authentication));
        return Result.ok();
    }

    /** 作者重新上架自己的资料 */
    @PutMapping("/{id}/online")
    public Result<Void> online(@PathVariable Long id, Authentication authentication) {
        materialService.online(id, currentUserId(authentication));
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
