package com.chuanxin.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 讨论帖列表项
 */
@Data
public class PostVO {
    private Long id;
    private String title;
    private String content;
    private Long userId;
    private String username;
    private Integer commentCount;
    private LocalDateTime createdAt;
}
