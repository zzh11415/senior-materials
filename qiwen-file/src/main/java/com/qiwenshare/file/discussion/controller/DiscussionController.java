package com.qiwenshare.file.discussion.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.file.discussion.dto.PostCommentDTO;
import com.qiwenshare.file.discussion.dto.PostDTO;
import com.qiwenshare.file.discussion.service.DiscussionService;
import com.qiwenshare.file.discussion.vo.PostDetailVO;
import com.qiwenshare.file.discussion.vo.PostListVO;
import com.qiwenshare.file.material.util.ChuanxinUserUtil;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Collections;

/**
 * 公共讨论空间
 */
@RestController
@RequestMapping("/discussion")
public class DiscussionController {

    @Resource
    private DiscussionService discussionService;
    @Resource
    private ChuanxinUserUtil userUtil;

    @GetMapping("/list")
    public RestResult<PostListVO> list(@RequestParam(value = "keyword", required = false) String keyword,
                                       @RequestParam(value = "currentPage", defaultValue = "1") long currentPage,
                                       @RequestParam(value = "pageCount", defaultValue = "10") long pageCount) {
        return discussionService.list(keyword, currentPage, pageCount);
    }

    @GetMapping("/detail/{postId}")
    public RestResult<PostDetailVO> detail(@PathVariable("postId") String postId) {
        return RestResult.success().data(discussionService.detail(postId));
    }

    @PostMapping
    public RestResult<Object> create(@RequestBody PostDTO dto, HttpServletRequest request) {
        String userId = userUtil.requireUserId(request);
        String postId = discussionService.create(userId, dto);
        return RestResult.success().data(Collections.singletonMap("postId", postId));
    }

    @PostMapping("/comment")
    public RestResult<Object> comment(@RequestBody PostCommentDTO dto, HttpServletRequest request) {
        discussionService.comment(userUtil.requireUserId(request), dto);
        return RestResult.success().message("回复成功");
    }

    @DeleteMapping("/{postId}")
    public RestResult<Object> delete(@PathVariable("postId") String postId, HttpServletRequest request) {
        String userId = userUtil.requireUserId(request);
        discussionService.delete(postId, userId, userUtil.isAdmin(userId));
        return RestResult.success().message("删除成功");
    }
}
