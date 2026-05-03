package org.example.newsweb.dto;

import lombok.Data;

@Data
public class ChatMessageDTO {
    private Long receiverId;
    private String content;
}
