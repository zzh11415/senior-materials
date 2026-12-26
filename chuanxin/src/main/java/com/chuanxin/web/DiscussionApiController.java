package com.chuanxin.web;

import com.chuanxin.common.Result;
import com.chuanxin.dto.PostCommentCreateDto;
import com.chuanxin.dto.PostCreateDto;
import com.chuanxin.service.CurrentUserService;
import com.chuanxin.service.DiscussionService;
import com.chuanxin.vo.PageResult;
import com.chuanxin.vo.PostDetailVO;
import com.chuanxin.vo.PostVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 公共讨论空间
 */
@RestController
@RequestMapping("/api/discussions")
@RequiredArgsConstructor
public class DiscussionApiController {

    private final DiscussionService discussionService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public Result<PageResult<PostVO>> page(@RequestParam(required = false) String keyword,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return Result.ok(discussionService.page(keyword, page, size));
    }

    @GetMapping("/{id}")
    public Result<PostDetailVO> detail(@PathVariable Long id) {
        return Result.ok(discussionService.detail(id));
    }

    @PostMapping
    public Result<Map<String, Object>> create(@Valid @RequestBody PostCreateDto dto, Authentication authentication) {
        Long id = discussionService.create(currentUserService.requireId(authentication), dto);
        return Result.ok(Map.of("id", id));
    }

    @PostMapping("/{id}/comments")
    public Result<Map<String, Object>> comment(@PathVariable Long id,
                                               @Valid @RequestBody PostCommentCreateDto dto,
                                               Authentication authentication) {
        Long commentId = discussionService.comment(currentUserService.requireId(authentication), id, dto);
        return Result.ok(Map.of("id", commentId));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, Authentication authentication) {
        Long userId = currentUserService.requireId(authentication);
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        discussionService.delete(id, userId, admin);
        return Result.ok();
    }
}
