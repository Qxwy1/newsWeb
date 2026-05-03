package org.example.newsweb.entity;

import lombok.Data;

@Data
public class PrivateMessage {
    private Long id;
    private Long senderId;
    private Long receiverId;
    private String content;
    private Boolean isRead;
    private String createdTime;
}
