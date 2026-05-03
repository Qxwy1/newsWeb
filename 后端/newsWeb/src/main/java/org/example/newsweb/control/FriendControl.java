package org.example.newsweb.control;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.newsweb.Component.ChatWebSocketHandler;
import org.example.newsweb.dto.FriendRequestDTO;
import org.example.newsweb.entity.FriendRequest;
import org.example.newsweb.entity.User;
import org.example.newsweb.result.Result;
import org.example.newsweb.service.ServeImpl.FriendServiceImpl;
import org.example.newsweb.service.ServeImpl.UserServiceImpl;
import org.example.newsweb.util.ThreadLocalUtil;
import org.example.newsweb.vo.FriendRequestVO;
import org.example.newsweb.vo.FriendshipVO;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/friend")
@Slf4j
public class FriendControl {

    @Resource
    private FriendServiceImpl friendService;

    @Resource
    private ChatWebSocketHandler chatWebSocketHandler;

    @Resource
    private UserServiceImpl userService;

    @PostMapping("/request")
    public Result sendRequest(@RequestBody FriendRequestDTO dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("userId")).longValue();
        String username = (String) claims.get("username");

        if (dto.getReceiverId().equals(userId)) {
            return Result.error("不能添加自己为好友");
        }

        User receiver = userService.getUserById(dto.getReceiverId());
        if (receiver == null) {
            return Result.error("用户不存在");
        }

        try {
            FriendRequest request = new FriendRequest();
            request.setSenderId(userId);
            request.setReceiverId(dto.getReceiverId());
            friendService.sendRequest(request);

            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "friend_request");
            notification.put("senderId", userId);
            notification.put("senderName", username);
            chatWebSocketHandler.sendMessageToUser(dto.getReceiverId(), notification);

            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/requests/received")
    public Result<List<FriendRequestVO>> getReceivedRequests() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("userId")).longValue();
        List<FriendRequestVO> list = friendService.getReceivedRequests(userId);
        return Result.success(list);
    }

    @GetMapping("/requests/sent")
    public Result<List<FriendRequestVO>> getSentRequests() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("userId")).longValue();
        List<FriendRequestVO> list = friendService.getSentRequests(userId);
        return Result.success(list);
    }

    @PutMapping("/request/{id}/accept")
    public Result acceptRequest(@PathVariable Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("userId")).longValue();

        try {
            friendService.acceptRequest(id, userId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/request/{id}/reject")
    public Result rejectRequest(@PathVariable Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("userId")).longValue();

        try {
            friendService.rejectRequest(id, userId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<FriendshipVO>> getFriendsList() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("userId")).longValue();
        List<FriendshipVO> list = friendService.getFriendsList(userId);
        return Result.success(list);
    }

    @DeleteMapping("/{friendId}")
    public Result deleteFriend(@PathVariable Long friendId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("userId")).longValue();

        try {
            friendService.deleteFriend(userId, friendId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
