package com.chuanxin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发表评论 / 回复
 */
@Data
public class CommentCreateDto {

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论最多 1000 字")
    private String content;

    /** 回复的父评论 id，为空表示一级评论 */
    private Long parentId;
}
