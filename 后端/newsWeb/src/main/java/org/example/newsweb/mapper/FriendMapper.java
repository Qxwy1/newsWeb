package org.example.newsweb.mapper;

import org.apache.ibatis.annotations.*;
import org.example.newsweb.entity.FriendRequest;
import org.example.newsweb.entity.Friendship;
import org.example.newsweb.vo.FriendRequestVO;
import org.example.newsweb.vo.FriendshipVO;

import java.util.List;

@Mapper
public interface FriendMapper {

    @Insert("insert into friend_requests(sender_id, receiver_id, status, created_time) " +
            "values(#{senderId}, #{receiverId}, 'PENDING', now())")
    void insertRequest(FriendRequest request);

    @Select("select * from friend_requests where sender_id = #{senderId} and receiver_id = #{receiverId} and status = 'PENDING'")
    FriendRequest findPendingRequest(@Param("senderId") Long senderId, @Param("receiverId") Long receiverId);

    @Select("select * from friend_requests where ((sender_id = #{userId1} and receiver_id = #{userId2}) " +
            "or (sender_id = #{userId2} and receiver_id = #{userId1})) and status = 'PENDING'")
    FriendRequest findPendingRequestBetween(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    @Select("select fr.id, fr.sender_id, u1.username as senderName, fr.receiver_id, u2.username as receiverName, " +
            "fr.status, fr.created_time " +
            "from friend_requests fr " +
            "left join user u1 on fr.sender_id = u1.id " +
            "left join user u2 on fr.receiver_id = u2.id " +
            "where fr.receiver_id = #{userId} and fr.status = 'PENDING' " +
            "order by fr.created_time desc")
    List<FriendRequestVO> getReceivedRequests(Long userId);

    @Select("select fr.id, fr.sender_id, u1.username as senderName, fr.receiver_id, u2.username as receiverName, " +
            "fr.status, fr.created_time " +
            "from friend_requests fr " +
            "left join user u1 on fr.sender_id = u1.id " +
            "left join user u2 on fr.receiver_id = u2.id " +
            "where fr.sender_id = #{userId} " +
            "order by fr.created_time desc")
    List<FriendRequestVO> getSentRequests(Long userId);

    @Select("select * from friend_requests where id = #{id}")
    FriendRequest getRequestById(Long id);

    @Update("update friend_requests set status = #{status}, updated_time = now() where id = #{id}")
    void updateRequestStatus(@Param("id") Long id, @Param("status") String status);

    @Delete("delete from friend_requests where id = #{id}")
    void deleteRequest(Long id);

    @Delete("delete from friend_requests where (sender_id = #{userId1} and receiver_id = #{userId2}) " +
            "or (sender_id = #{userId2} and receiver_id = #{userId1})")
    void deleteRequestsBetween(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    @Insert("insert into friendships(user_id, friend_id, created_time) values(#{userId}, #{friendId}, now())")
    void insertFriendship(Friendship friendship);

    @Select("select * from friendships where user_id = #{userId} and friend_id = #{friendId}")
    Friendship findFriendship(@Param("userId") Long userId, @Param("friendId") Long friendId);

    /* 双向检查好友关系，因为friendship是(user_id,friend_id)单向存储，需查两个方向 */
    @Select("select * from friendships where (user_id = #{userId1} and friend_id = #{userId2}) " +
            "or (user_id = #{userId2} and friend_id = #{userId1}) limit 1")
    Friendship findFriendshipBetween(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    @Select("select f.id, f.friend_id, u.username as friendName, f.created_time, " +
            "(select count(*) from private_messages pm " +
            "where pm.sender_id = f.friend_id and pm.receiver_id = f.user_id and pm.is_read = false) as unreadCount " +
            "from friendships f " +
            "left join user u on f.friend_id = u.id " +
            "where f.user_id = #{userId} " +
            "order by f.created_time desc")
    List<FriendshipVO> getFriendsList(Long userId);

    @Delete("delete from friendships where (user_id = #{userId} and friend_id = #{friendId}) " +
            "or (user_id = #{friendId} and friend_id = #{userId})")
    void deleteFriendship(@Param("userId") Long userId, @Param("friendId") Long friendId);
}
