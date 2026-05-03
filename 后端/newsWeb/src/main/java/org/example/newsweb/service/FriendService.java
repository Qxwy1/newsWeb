package org.example.newsweb.service;

import org.example.newsweb.entity.FriendRequest;
import org.example.newsweb.entity.Friendship;
import org.example.newsweb.vo.FriendRequestVO;
import org.example.newsweb.vo.FriendshipVO;

import java.util.List;

public interface FriendService {

    void sendRequest(FriendRequest request);

    List<FriendRequestVO> getReceivedRequests(Long userId);

    List<FriendRequestVO> getSentRequests(Long userId);

    void acceptRequest(Long requestId, Long userId);

    void rejectRequest(Long requestId, Long userId);

    List<FriendshipVO> getFriendsList(Long userId);

    void deleteFriend(Long userId, Long friendId);

    boolean isFriend(Long userId, Long friendId);
}
