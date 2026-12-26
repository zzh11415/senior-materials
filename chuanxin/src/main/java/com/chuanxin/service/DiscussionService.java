package com.chuanxin.service;

import com.chuanxin.common.BizException;
import com.chuanxin.common.ResultCode;
import com.chuanxin.dto.PostCommentCreateDto;
import com.chuanxin.dto.PostCreateDto;
import com.chuanxin.entity.Post;
import com.chuanxin.entity.PostComment;
import com.chuanxin.entity.User;
import com.chuanxin.repository.PostCommentRepository;
import com.chuanxin.repository.PostRepository;
import com.chuanxin.repository.UserRepository;
import com.chuanxin.vo.PageResult;
import com.chuanxin.vo.PostCommentVO;
import com.chuanxin.vo.PostDetailVO;
import com.chuanxin.vo.PostVO;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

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
@RequiredArgsConstructor
public class DiscussionService {

    private final PostRepository postRepository;
    private final PostCommentRepository postCommentRepository;
    private final UserRepository userRepository;

    public PageResult<PostVO> page(String keyword, int page, int size) {
        Pageable pageable = pageable(page, size);
        Specification<Post> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), 0));
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(cb.like(root.get("title"), like), cb.like(root.get("content"), like)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Post> result = postRepository.findAll(spec, pageable);
        return PageResult.of(result, toVOs(result.getContent()));
    }

    public PostDetailVO detail(Long id) {
        Post post = postRepository.findById(id)
                .filter(p -> p.getStatus() != null && p.getStatus() == 0)
                .orElseThrow(() -> new BizException(ResultCode.POST_NOT_FOUND));
        PostDetailVO vo = new PostDetailVO();
        fill(vo, post, userNames(Set.of(post.getUserId())));
        List<PostComment> comments = postCommentRepository.findByPostIdOrderByCreatedAtAsc(id);
        Set<Long> userIds = new HashSet<>();
        for (PostComment comment : comments) {
            userIds.add(comment.getUserId());
        }
        Map<Long, String> names = userNames(userIds);
        List<PostCommentVO> commentVOs = new ArrayList<>();
        for (PostComment comment : comments) {
            commentVOs.add(toCommentVO(comment, names));
        }
        vo.setComments(commentVOs);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(Long userId, PostCreateDto dto) {
        Post post = new Post(userId, dto.getTitle().trim(), dto.getContent().trim());
        postRepository.save(post);
        return post.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public Long comment(Long userId, Long postId, PostCommentCreateDto dto) {
        Post post = postRepository.findById(postId)
                .filter(p -> p.getStatus() != null && p.getStatus() == 0)
                .orElseThrow(() -> new BizException(ResultCode.POST_NOT_FOUND));
        if (dto.getParentId() != null) {
            PostComment parent = postCommentRepository.findById(dto.getParentId())
                    .orElseThrow(() -> new BizException(ResultCode.BAD_REQUEST, "回复的评论不存在"));
            if (!parent.getPostId().equals(postId)) {
                throw new BizException(ResultCode.BAD_REQUEST, "回复的评论不存在");
            }
        }
        PostComment comment = postCommentRepository.save(
                new PostComment(postId, userId, dto.getContent().trim(), dto.getParentId()));
        post.setCommentCount((post.getCommentCount() == null ? 0 : post.getCommentCount()) + 1);
        postRepository.save(post);
        return comment.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long userId, boolean admin) {
        Post post = postRepository.findById(id)
                .filter(p -> p.getStatus() != null && p.getStatus() == 0)
                .orElseThrow(() -> new BizException(ResultCode.POST_NOT_FOUND));
        if (!admin && !post.getUserId().equals(userId)) {
            throw new BizException(ResultCode.POST_DELETE_FORBIDDEN);
        }
        post.setStatus(1);
        postRepository.save(post);
    }

    private Pageable pageable(int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = (size <= 0 || size > 50) ? 10 : size;
        return PageRequest.of(safePage - 1, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private List<PostVO> toVOs(List<Post> posts) {
        List<PostVO> result = new ArrayList<>();
        if (posts.isEmpty()) {
            return result;
        }
        Set<Long> userIds = new HashSet<>();
        for (Post post : posts) {
            userIds.add(post.getUserId());
        }
        Map<Long, String> names = userNames(userIds);
        for (Post post : posts) {
            PostVO vo = new PostVO();
            fill(vo, post, names);
            result.add(vo);
        }
        return result;
    }

    private void fill(PostVO vo, Post post, Map<Long, String> names) {
        vo.setId(post.getId());
        vo.setTitle(post.getTitle());
        vo.setContent(post.getContent());
        vo.setUserId(post.getUserId());
        vo.setUsername(names.get(post.getUserId()));
        vo.setCommentCount(post.getCommentCount());
        vo.setCreatedAt(post.getCreatedAt());
    }

    private PostCommentVO toCommentVO(PostComment comment, Map<Long, String> names) {
        PostCommentVO vo = new PostCommentVO();
        vo.setId(comment.getId());
        vo.setPostId(comment.getPostId());
        vo.setUserId(comment.getUserId());
        vo.setUsername(names.get(comment.getUserId()));
        vo.setContent(comment.getContent());
        vo.setParentId(comment.getParentId());
        vo.setCreatedAt(comment.getCreatedAt());
        return vo;
    }

    private Map<Long, String> userNames(Set<Long> userIds) {
        Map<Long, String> names = new HashMap<>();
        for (User user : userRepository.findAllById(userIds)) {
            names.put(user.getId(), user.getUsername());
        }
        return names;
    }
}
