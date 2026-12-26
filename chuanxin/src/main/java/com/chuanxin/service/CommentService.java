package com.chuanxin.service;

import com.chuanxin.common.BizException;
import com.chuanxin.common.ResultCode;
import com.chuanxin.dto.CommentCreateDto;
import com.chuanxin.entity.Comment;
import com.chuanxin.entity.Material;
import com.chuanxin.entity.User;
import com.chuanxin.repository.CommentRepository;
import com.chuanxin.repository.MaterialRepository;
import com.chuanxin.repository.UserRepository;
import com.chuanxin.vo.CommentVO;
import com.chuanxin.vo.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 评论业务：公开分页查看；登录后发表；回复仅限资料上传者
 */
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final MaterialRepository materialRepository;
    private final UserRepository userRepository;

    public PageResult<CommentVO> page(Long materialId, int page, int size) {
        ensureMaterial(materialId);
        int safePage = Math.max(page, 1);
        int safeSize = (size <= 0 || size > 50) ? 10 : size;
        Pageable pageable = PageRequest.of(safePage - 1, safeSize, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Comment> result = commentRepository.findByMaterialId(materialId, pageable);

        Set<Long> userIds = new HashSet<>();
        for (Comment comment : result.getContent()) {
            userIds.add(comment.getUserId());
        }
        // 回复需要展示「回复 @某人」：查出父评论作者
        Set<Long> parentIds = new HashSet<>();
        for (Comment comment : result.getContent()) {
            if (comment.getParentId() != null) {
                parentIds.add(comment.getParentId());
            }
        }
        Map<Long, Long> parentAuthors = new HashMap<>();
        if (!parentIds.isEmpty()) {
            for (Comment parent : commentRepository.findAllById(parentIds)) {
                parentAuthors.put(parent.getId(), parent.getUserId());
                userIds.add(parent.getUserId());
            }
        }
        Map<Long, String> usernames = new HashMap<>();
        for (User user : userRepository.findAllById(userIds)) {
            usernames.put(user.getId(), user.getUsername());
        }

        List<CommentVO> list = new ArrayList<>();
        for (Comment comment : result.getContent()) {
            CommentVO vo = new CommentVO();
            vo.setId(comment.getId());
            vo.setMaterialId(comment.getMaterialId());
            vo.setUserId(comment.getUserId());
            vo.setUsername(usernames.get(comment.getUserId()));
            vo.setContent(comment.getContent());
            vo.setParentId(comment.getParentId());
            if (comment.getParentId() != null) {
                vo.setReplyToUsername(usernames.get(parentAuthors.get(comment.getParentId())));
            }
            vo.setCreatedAt(comment.getCreatedAt());
            list.add(vo);
        }
        return PageResult.of(result, list);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(Long materialId, Long userId, CommentCreateDto dto) {
        Material material = ensureMaterial(materialId);
        String content = dto.getContent() == null ? null : dto.getContent().trim();
        if (content == null || content.isEmpty()) {
            throw new BizException(ResultCode.BAD_REQUEST, "评论内容不能为空");
        }
        if (content.length() > 1000) {
            throw new BizException(ResultCode.BAD_REQUEST, "评论最多 1000 字");
        }

        Long parentId = dto.getParentId();
        if (parentId != null) {
            Comment parent = commentRepository.findById(parentId)
                    .orElseThrow(() -> new BizException(ResultCode.NOT_FOUND, "父评论不存在"));
            if (!parent.getMaterialId().equals(materialId)) {
                throw new BizException(ResultCode.BAD_REQUEST, "父评论不属于该资料");
            }
            if (!material.getUploaderId().equals(userId)) {
                throw new BizException(ResultCode.FORBIDDEN, "只有资料上传者可以回复评论");
            }
        }

        Comment comment = new Comment();
        comment.setMaterialId(materialId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setParentId(parentId);
        commentRepository.save(comment);
        return comment.getId();
    }

    private Material ensureMaterial(Long materialId) {
        return materialRepository.findById(materialId)
                .orElseThrow(() -> new BizException(ResultCode.MATERIAL_NOT_FOUND));
    }
}
