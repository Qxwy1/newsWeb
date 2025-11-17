package org.example.newsweb.entity;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class News {
    private Long id;
    private Long userId;
    private String title;

    private String content;
    private String image;
    private String category;

    private LocalDateTime createdTime;

    private int like_count;

}
