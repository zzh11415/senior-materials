package com.qiwenshare.file.discussion.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 公共讨论帖
 */
@Data
@TableName("post")
public class Post {

    @TableId(value = "postId", type = IdType.INPUT)
    private String postId;

    private String userId;

    private String title;

    private String content;

    private Integer commentCount;

    /** 0 正常 1 已删除 */
    private Integer status;

    private String createTime;
}
