package com.qiwenshare.file.discussion.vo;

import lombok.Data;

import java.util.List;

/**
 * 讨论帖详情
 */
@Data
public class PostDetailVO {
    private String postId;
    private String title;
    private String content;
    private String userId;
    private String userName;
    private Integer commentCount;
    private String createTime;
    private List<PostCommentVO> comments;
}
