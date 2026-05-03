package org.example.newsweb.vo;

import lombok.Data;

@Data
public class PrivateMessageVO {
    private Long id;
    private Long senderId;
    private String senderName;
    private Long receiverId;
    private String receiverName;
    private String content;
    private Boolean isRead;
    private String createdTime;
}
