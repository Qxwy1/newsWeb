package org.example.newsweb.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NewsVO {
    private Long id;
    private String  email;
    private String title;
    private String username;
    private String content;
    private String image;
    private String category;

    private LocalDateTime createdTime;
    private Boolean likeOrNot;
    private int likeCount;
}
