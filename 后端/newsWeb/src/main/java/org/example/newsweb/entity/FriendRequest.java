package org.example.newsweb.entity;

import lombok.Data;

@Data
public class FriendRequest {
    private Long id;
    private Long senderId;
    private Long receiverId;
    private String status;
    private String createdTime;
    private String updatedTime;
}
