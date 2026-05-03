package org.example.newsweb.service.ServeImpl;

import jakarta.annotation.Resource;
import org.example.newsweb.entity.PrivateMessage;
import org.example.newsweb.mapper.PrivateMessageMapper;
import org.example.newsweb.service.ChatService;
import org.example.newsweb.vo.PrivateMessageVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatServiceImpl implements ChatService {

    @Resource
    private PrivateMessageMapper privateMessageMapper;

    @Override
    public void sendMessage(PrivateMessage message) {
        privateMessageMapper.insertMessage(message);
    }

    @Override
    public List<PrivateMessageVO> getRecentMessages(Long userId, Long friendId) {
        return privateMessageMapper.getRecentMessages(userId, friendId);
    }

    @Override
    public List<PrivateMessageVO> getMessagesBefore(Long userId, Long friendId, Long beforeId) {
        return privateMessageMapper.getMessagesBefore(userId, friendId, beforeId);
    }

    @Override
    public void deleteMessagesBetween(Long userId, Long friendId) {
        privateMessageMapper.deleteMessagesBetween(userId, friendId);
    }

    @Override
    public int getUnreadCount(Long userId, Long friendId) {
        return privateMessageMapper.getUnreadCount(userId, friendId);
    }

    @Override
    public void markAsRead(Long userId, Long friendId) {
        privateMessageMapper.markAsRead(userId, friendId);
    }
}
