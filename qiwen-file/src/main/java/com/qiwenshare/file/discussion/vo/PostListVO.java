package com.qiwenshare.file.discussion.vo;

import lombok.Data;

/**
 * 讨论帖列表项
 */
@Data
public class PostListVO {
    private String postId;
    private String title;
    private String content;
    private String userId;
    private String userName;
    private Integer commentCount;
    private String createTime;
}
