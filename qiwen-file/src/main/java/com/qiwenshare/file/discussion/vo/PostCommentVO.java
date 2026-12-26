package com.qiwenshare.file.discussion.vo;

import lombok.Data;

/**
 * 讨论回复
 */
@Data
public class PostCommentVO {
    private Long postCommentId;
    private String postId;
    private String userId;
    private String userName;
    private String content;
    private Long parentId;
    private String createTime;
}
