package com.chuanxin.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资料评论
 */
@Data
public class CommentVO {

    private Long id;
    private Long materialId;
    private Long userId;
    private String username;
    private String content;
    /** 为空表示一级评论；不为空表示对某条评论的回复（只有资料上传者可以回复） */
    private Long parentId;
    /** 被回复评论的作者用户名，一级评论为 null，便于前端显示「回复 @xxx」 */
    private String replyToUsername;
    private LocalDateTime createdAt;
}
