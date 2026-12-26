package com.chuanxin.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 讨论回复
 */
@Data
public class PostCommentVO {
    private Long id;
    private Long postId;
    private Long userId;
    private String username;
    private String content;
    private Long parentId;
    private LocalDateTime createdAt;
}
