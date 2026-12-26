package com.qiwenshare.file.material.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 评论 / 回复：parentId 为空是评论，否则是对某条评论的回复
 */
@Data
@TableName("comment")
public class Comment {

    @TableId(value = "commentId", type = IdType.AUTO)
    private Long commentId;

    private String materialId;

    private String userId;

    private String content;

    private Long parentId;

    private String createTime;
}
