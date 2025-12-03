package org.example.newsweb.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentLikes {
    private Long commentId;
    private Long userId;
    private LocalDateTime createTime;
}
