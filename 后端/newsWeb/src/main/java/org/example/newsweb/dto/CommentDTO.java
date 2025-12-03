package org.example.newsweb.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentDTO {
    private Long newsId;
    private Long userId;
    private Long parentId;
    private Long rootId;
    private String content;
}
