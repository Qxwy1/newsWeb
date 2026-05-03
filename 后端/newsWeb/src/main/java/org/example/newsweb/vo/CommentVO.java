package org.example.newsweb.vo;

import lombok.Data;
import org.example.newsweb.entity.Comment;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long newsId;
    private Long userId;
    private Long parentId;
    private Long rootId;
    private String content;
    private LocalDateTime createdTime;
    private int likeCount;
    private Boolean status;
    private String username;
    private List<CommentVO> replies;
}
