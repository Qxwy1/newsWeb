package org.example.newsweb.vo;

import lombok.Data;

@Data
public class FriendRequestVO {
    private Long id;
    private Long senderId;
    private String senderName;
    private Long receiverId;
    private String receiverName;
    private String status;
    private String createdTime;
}
