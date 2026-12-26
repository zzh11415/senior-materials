package com.qiwenshare.file.material.dto;

import lombok.Data;

/**
 * 发表评论 / 回复
 */
@Data
public class CommentDTO {
    private String materialId;
    private String content;
    /** 为空表示评论；不为空表示回复某条评论 */
    private Long parentId;
}
