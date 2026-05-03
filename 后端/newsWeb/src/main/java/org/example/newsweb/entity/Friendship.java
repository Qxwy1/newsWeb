package org.example.newsweb.entity;

import lombok.Data;

@Data
public class Friendship {
    private Long id;
    private Long userId;
    private Long friendId;
    private String createdTime;
}
