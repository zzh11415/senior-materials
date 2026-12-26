package com.qiwenshare.file.discussion.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.domain.user.UserBean;
import com.qiwenshare.file.discussion.domain.Post;
import com.qiwenshare.file.discussion.domain.PostComment;
import com.qiwenshare.file.discussion.dto.PostCommentDTO;
import com.qiwenshare.file.discussion.dto.PostDTO;
import com.qiwenshare.file.discussion.mapper.PostCommentMapper;
import com.qiwenshare.file.discussion.mapper.PostMapper;
import com.qiwenshare.file.discussion.vo.PostCommentVO;
import com.qiwenshare.file.discussion.vo.PostDetailVO;
import com.qiwenshare.file.discussion.vo.PostListVO;
import com.qiwenshare.file.mapper.UserMapper;
import com.qiwenshare.file.material.exception.BusinessException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 公共讨论空间
 */
@Service
public class DiscussionService extends ServiceImpl<PostMapper, Post> {

    @Resource
    private PostMapper postMapper;
    @Resource
    private PostCommentMapper postCommentMapper;
    @Resource
    private UserMapper userMapper;

    public RestResult<PostListVO> list(String keyword, long currentPage, long pageCount) {
        Page<Post> pageParam = new Page<>(currentPage < 1 ? 1 : currentPage, pageCount < 1 ? 10 : pageCount);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getStatus, 0);
        if (StringUtils.isNotBlank(keyword)) {
            String key = keyword.trim();
            wrapper.and(w -> w.like(Post::getTitle, key).or().like(Post::getContent, key));
        }
        wrapper.orderByDesc(Post::getCreateTime);
        IPage<Post> result = page(pageParam, wrapper);

        Set<String> userIds = new HashSet<>();
        for (Post post : result.getRecords()) {
            userIds.add(post.getUserId());
        }
        Map<String, String> names = userNames(userIds);

        List<PostListVO> vos = new ArrayList<>();
        for (Post post : result.getRecords()) {
            PostListVO vo = new PostListVO();
            BeanUtil.copyProperties(post, vo);
            vo.setUserName(names.get(post.getUserId()));
            vos.add(vo);
        }
        return RestResult.success().dataList(vos, result.getTotal());
    }

    public PostDetailVO detail(String postId) {
        Post post = getById(postId);
        if (post == null || post.getStatus() == null || post.getStatus() != 0) {
            throw BusinessException.notFound("帖子不存在");
        }
        PostDetailVO vo = new PostDetailVO();
        BeanUtil.copyProperties(post, vo);
        vo.setUserName(userNames(java.util.Collections.singleton(post.getUserId())).get(post.getUserId()));

        List<PostComment> comments = postCommentMapper.selectList(new LambdaQueryWrapper<PostComment>()
                .eq(PostComment::getPostId, postId)
                .orderByAsc(PostComment::getCreateTime)
                .orderByAsc(PostComment::getPostCommentId));
        Set<String> userIds = new HashSet<>();
        for (PostComment comment : comments) {
            userIds.add(comment.getUserId());
        }
        Map<String, String> names = userNames(userIds);
        List<PostCommentVO> commentVOs = new ArrayList<>();
        for (PostComment comment : comments) {
            PostCommentVO c = new PostCommentVO();
            BeanUtil.copyProperties(comment, c);
            c.setUserName(names.get(comment.getUserId()));
            commentVOs.add(c);
        }
        vo.setComments(commentVOs);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public String create(String userId, PostDTO dto) {
        if (dto == null) {
            throw BusinessException.badRequest("参数错误");
        }
        String title = dto.getTitle() == null ? "" : dto.getTitle().trim();
        String content = dto.getContent() == null ? "" : dto.getContent().trim();
        if (title.isEmpty() || content.isEmpty()) {
            throw BusinessException.badRequest("标题和内容不能为空");
        }
        if (title.length() > 100 || content.length() > 2000) {
            throw BusinessException.badRequest("标题最多 100 字，内容最多 2000 字");
        }
        Post post = new Post();
        post.setPostId(IdUtil.getSnowflakeNextIdStr());
        post.setUserId(userId);
        post.setTitle(title);
        post.setContent(content);
        post.setCommentCount(0);
        post.setStatus(0);
        post.setCreateTime(DateUtil.getCurrentTime());
        save(post);
        return post.getPostId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void comment(String userId, PostCommentDTO dto) {
        if (dto == null || StringUtils.isBlank(dto.getPostId())) {
            throw BusinessException.badRequest("参数错误");
        }
        String content = dto.getContent() == null ? "" : dto.getContent().trim();
        if (content.isEmpty()) {
            throw BusinessException.badRequest("回复内容不能为空");
        }
        if (content.length() > 1000) {
            throw BusinessException.badRequest("回复最多 1000 字");
        }
        Post post = getById(dto.getPostId());
        if (post == null || post.getStatus() == null || post.getStatus() != 0) {
            throw BusinessException.notFound("帖子不存在");
        }
        if (dto.getParentId() != null) {
            PostComment parent = postCommentMapper.selectById(dto.getParentId());
            if (parent == null || !parent.getPostId().equals(dto.getPostId())) {
                throw BusinessException.badRequest("回复的评论不存在");
            }
        }
        PostComment comment = new PostComment();
        comment.setPostId(dto.getPostId());
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setParentId(dto.getParentId());
        comment.setCreateTime(DateUtil.getCurrentTime());
        postCommentMapper.insert(comment);
        update(new LambdaUpdateWrapper<Post>()
                .setSql("commentCount = commentCount + 1")
                .eq(Post::getPostId, dto.getPostId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(String postId, String userId, boolean admin) {
        Post post = getById(postId);
        if (post == null || post.getStatus() == null || post.getStatus() != 0) {
            throw BusinessException.notFound("帖子不存在");
        }
        if (!admin && !post.getUserId().equals(userId)) {
            throw BusinessException.forbidden("只能删除自己的帖子");
        }
        update(new LambdaUpdateWrapper<Post>()
                .set(Post::getStatus, 1)
                .eq(Post::getPostId, postId));
    }

    private Map<String, String> userNames(Set<String> userIds) {
        Map<String, String> names = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return names;
        }
        for (UserBean user : userMapper.selectBatchIds(userIds)) {
            names.put(user.getUserId(), user.getUsername());
        }
        return names;
    }
}
