package org.example.newsweb.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Comment {
    private Long id;
    private Long newsId;
    private Long userId;
    private Long parentId;
    private Long rootId;
    private String content;
    private LocalDateTime createdTime;
    private int likeCount;
    private Boolean status;
}
