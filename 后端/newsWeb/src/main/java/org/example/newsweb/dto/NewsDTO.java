package org.example.newsweb.dto;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class NewsDTO {
    private String email;
    private String username;
    private String title;
    private String content;
    private String image;
    private String category;
    private LocalDateTime createdTime;

    public void setCreateTime(LocalDateTime now) {
        this.createdTime = now;
    }
}
