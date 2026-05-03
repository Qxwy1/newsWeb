package org.example.newsweb.vo;

import lombok.Data;

@Data
public class FriendshipVO {
    private Long id;
    private Long friendId;
    private String friendName;
    private String createdTime;
    private Integer unreadCount;
}
