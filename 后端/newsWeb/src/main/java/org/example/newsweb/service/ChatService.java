package org.example.newsweb.service;

import org.example.newsweb.entity.PrivateMessage;
import org.example.newsweb.vo.PrivateMessageVO;

import java.util.List;

public interface ChatService {

    void sendMessage(PrivateMessage message);

    List<PrivateMessageVO> getRecentMessages(Long userId, Long friendId);

    List<PrivateMessageVO> getMessagesBefore(Long userId, Long friendId, Long beforeId);

    void deleteMessagesBetween(Long userId, Long friendId);

    int getUnreadCount(Long userId, Long friendId);

    void markAsRead(Long userId, Long friendId);
}
