package com.chuanxin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 回复讨论
 */
@Data
public class PostCommentCreateDto {

    @NotBlank(message = "回复内容不能为空")
    @Size(max = 1000, message = "回复最多 1000 字")
    private String content;

    /** 为空表示回复帖子，否则回复某条回复 */
    private Long parentId;
}
