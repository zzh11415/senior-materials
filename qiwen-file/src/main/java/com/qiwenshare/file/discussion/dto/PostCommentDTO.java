package com.qiwenshare.file.discussion.dto;

import lombok.Data;

/**
 * 回复讨论
 */
@Data
public class PostCommentDTO {
    private String postId;
    private String content;
    private Long parentId;
}
