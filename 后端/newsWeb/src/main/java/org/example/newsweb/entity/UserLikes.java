package org.example.newsweb.entity;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class UserLikes {
    private Long id;
    private String email;
    private Long newsId;
    private LocalDateTime createTime;
}
