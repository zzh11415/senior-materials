package com.chuanxin.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 讨论帖详情（含回复）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PostDetailVO extends PostVO {
    private List<PostCommentVO> comments;
}
