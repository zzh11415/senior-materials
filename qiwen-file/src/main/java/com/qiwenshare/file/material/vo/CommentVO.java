package com.qiwenshare.file.material.vo;

import lombok.Data;

/**
 * 评论 / 回复
 */
@Data
public class CommentVO {
    private Long commentId;
    private String materialId;
    private String userId;
    private String userName;
    private String content;
    private Long parentId;
    private String createTime;
}
