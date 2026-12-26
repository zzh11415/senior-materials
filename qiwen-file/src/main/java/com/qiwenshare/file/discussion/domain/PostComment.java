package com.qiwenshare.file.discussion.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 讨论回复
 */
@Data
@TableName("post_comment")
public class PostComment {

    @TableId(value = "postCommentId", type = IdType.AUTO)
    private Long postCommentId;

    private String postId;

    private String userId;

    private String content;

    private Long parentId;

    private String createTime;
}
