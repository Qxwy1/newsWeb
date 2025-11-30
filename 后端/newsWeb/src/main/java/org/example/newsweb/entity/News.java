package org.example.newsweb.entity;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class News {
    private Long id;
    private String  email;
    private String title;
    private String username;
    private String content;
    private String image;
    private String category;

    private LocalDateTime createdTime;

    private int likeCount;

}
