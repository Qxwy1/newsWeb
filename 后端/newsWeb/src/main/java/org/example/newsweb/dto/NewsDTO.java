package org.example.newsweb.dto;

import java.time.LocalDateTime;

public class NewsDTO {
    private Long userId;
    private String title;

    private String content;
    private String image;
    private String category;

    private LocalDateTime createdTime;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = (long) userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDateTime  getCreateTime() {
        return createdTime;
    }

    public void setCreateTime(LocalDateTime  createdTime) {
        this.createdTime = createdTime;
    }
}
