package com.chuanxin.web;

import com.chuanxin.common.BizException;
import com.chuanxin.common.Result;
import com.chuanxin.common.ResultCode;
import com.chuanxin.dto.CommentCreateDto;
import com.chuanxin.entity.User;
import com.chuanxin.repository.UserRepository;
import com.chuanxin.service.CommentService;
import com.chuanxin.vo.CommentVO;
import com.chuanxin.vo.PageResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 资料评论接口
 * - GET  /api/materials/{id}/comments  公开分页
 * - POST /api/materials/{id}/comments  需登录（回复仅限资料上传者）
 */
@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class CommentApiController {

    private final CommentService commentService;
    private final UserRepository userRepository;

    @GetMapping("/{id}/comments")
    public Result<PageResult<CommentVO>> page(@PathVariable Long id,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return Result.ok(commentService.page(id, page, size));
    }

    @PostMapping("/{id}/comments")
    public Result<Map<String, Object>> create(@PathVariable Long id,
                                             @Valid @RequestBody CommentCreateDto dto,
                                             Authentication authentication) {
        Long userId = currentUserId(authentication);
        Long commentId = commentService.create(id, userId, dto);
        return Result.ok(Map.of("id", commentId));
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
