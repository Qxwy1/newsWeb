package org.example.newsweb.control;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.newsweb.Component.ChatWebSocketHandler;
import org.example.newsweb.dto.ChatMessageDTO;
import org.example.newsweb.entity.PrivateMessage;
import org.example.newsweb.result.Result;
import org.example.newsweb.service.ServeImpl.ChatServiceImpl;
import org.example.newsweb.service.ServeImpl.FriendServiceImpl;
import org.example.newsweb.util.ThreadLocalUtil;
import org.example.newsweb.vo.PrivateMessageVO;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
@Slf4j
public class ChatControl {

    @Resource
    private ChatServiceImpl chatService;

    @Resource
    private FriendServiceImpl friendService;

    @Resource
    private ChatWebSocketHandler chatWebSocketHandler;

    @PostMapping("/send")
    public Result<PrivateMessageVO> sendMessage(@RequestBody ChatMessageDTO dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("userId")).longValue();
        String username = (String) claims.get("username");

        if (dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            return Result.error("消息内容不能为空");
        }
        if (dto.getContent().length() > 2000) {
            return Result.error("消息长度不能超过2000字");
        }

        if (!friendService.isFriend(userId, dto.getReceiverId())) {
            return Result.error("不是好友，无法发送私信");
        }

        PrivateMessage message = new PrivateMessage();
        message.setSenderId(userId);
        message.setReceiverId(dto.getReceiverId());
        message.setContent(dto.getContent());
        chatService.sendMessage(message);

        Map<String, Object> wsMessage = new HashMap<>();
        wsMessage.put("type", "new_message");
        wsMessage.put("senderId", userId);
        wsMessage.put("senderName", username);
        wsMessage.put("content", dto.getContent());
        wsMessage.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        chatWebSocketHandler.sendMessageToUser(dto.getReceiverId(), wsMessage);

        log.info("用户{}向{}发送私信", userId, dto.getReceiverId());
        return Result.success();
    }

    @GetMapping("/{friendId}")
    public Result<List<PrivateMessageVO>> getMessages(@PathVariable Long friendId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("userId")).longValue();

        if (!friendService.isFriend(userId, friendId)) {
            return Result.error("不是好友，无法查看私信");
        }

        chatService.markAsRead(userId, friendId);
        List<PrivateMessageVO> messages = chatService.getRecentMessages(userId, friendId);
        Collections.reverse(messages);
        return Result.success(messages);
    }

    @GetMapping("/{friendId}/before/{beforeId}")
    public Result<List<PrivateMessageVO>> getMessagesBefore(@PathVariable Long friendId,
                                                             @PathVariable Long beforeId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("userId")).longValue();

        if (!friendService.isFriend(userId, friendId)) {
            return Result.error("不是好友，无法查看私信");
        }

        List<PrivateMessageVO> messages = chatService.getMessagesBefore(userId, friendId, beforeId);
        Collections.reverse(messages);
        return Result.success(messages);
    }
}
