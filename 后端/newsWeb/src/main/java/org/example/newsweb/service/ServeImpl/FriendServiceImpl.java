package org.example.newsweb.service.ServeImpl;

import jakarta.annotation.Resource;
import org.example.newsweb.entity.FriendRequest;
import org.example.newsweb.entity.Friendship;
import org.example.newsweb.mapper.FriendMapper;
import org.example.newsweb.mapper.PrivateMessageMapper;
import org.example.newsweb.service.FriendService;
import org.example.newsweb.vo.FriendRequestVO;
import org.example.newsweb.vo.FriendshipVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FriendServiceImpl implements FriendService {

    @Resource
    private FriendMapper friendMapper;

    @Resource
    private PrivateMessageMapper privateMessageMapper;

    @Override
    public void sendRequest(FriendRequest request) {
        /* 双向检查好友关系，因为friendship中(user_id,friend_id)是单向存储的 */
        Friendship friendship = friendMapper.findFriendshipBetween(request.getSenderId(), request.getReceiverId());
        if (friendship != null) {
            throw new RuntimeException("已经是好友");
        }
        FriendRequest existing = friendMapper.findPendingRequestBetween(request.getSenderId(), request.getReceiverId());
        if (existing != null) {
            throw new RuntimeException("已存在待处理的好友申请");
        }
        friendMapper.insertRequest(request);
    }

    @Override
    public List<FriendRequestVO> getReceivedRequests(Long userId) {
        return friendMapper.getReceivedRequests(userId);
    }

    @Override
    public List<FriendRequestVO> getSentRequests(Long userId) {
        return friendMapper.getSentRequests(userId);
    }

    @Override
    @Transactional
    public void acceptRequest(Long requestId, Long userId) {
        FriendRequest request = friendMapper.getRequestById(requestId);
        if (request == null) {
            throw new RuntimeException("申请不存在");
        }
        if (!request.getReceiverId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("申请已处理");
        }

        friendMapper.updateRequestStatus(requestId, "ACCEPTED");

        Friendship f1 = new Friendship();
        f1.setUserId(request.getSenderId());
        f1.setFriendId(request.getReceiverId());
        friendMapper.insertFriendship(f1);

        Friendship f2 = new Friendship();
        f2.setUserId(request.getReceiverId());
        f2.setFriendId(request.getSenderId());
        friendMapper.insertFriendship(f2);
    }

    @Override
    public void rejectRequest(Long requestId, Long userId) {
        FriendRequest request = friendMapper.getRequestById(requestId);
        if (request == null) {
            throw new RuntimeException("申请不存在");
        }
        if (!request.getReceiverId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("申请已处理");
        }
        friendMapper.updateRequestStatus(requestId, "REJECTED");
    }

    @Override
    public List<FriendshipVO> getFriendsList(Long userId) {
        return friendMapper.getFriendsList(userId);
    }

    @Override
    @Transactional
    public void deleteFriend(Long userId, Long friendId) {
        Friendship friendship = friendMapper.findFriendshipBetween(userId, friendId);
        if (friendship == null) {
            throw new RuntimeException("不是好友关系");
        }
        /* 同时清理好友关系、聊天记录、好友申请，保证数据一致性 */
        friendMapper.deleteFriendship(userId, friendId);
        privateMessageMapper.deleteMessagesBetween(userId, friendId);
        friendMapper.deleteRequestsBetween(userId, friendId);
    }

    @Override
    public boolean isFriend(Long userId, Long friendId) {
        return friendMapper.findFriendshipBetween(userId, friendId) != null;
    }
}
