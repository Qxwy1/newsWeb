package org.example.newsweb.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Comment {
    private Long newsId;
    private Long userId;
    private Long parentId;
    private Long rootId;
    private String content;
    private LocalDateTime createTime;
    private int likeCount;
    private Boolean status;
}
