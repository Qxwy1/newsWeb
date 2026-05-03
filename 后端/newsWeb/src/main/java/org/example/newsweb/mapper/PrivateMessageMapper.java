package org.example.newsweb.mapper;

import org.apache.ibatis.annotations.*;
import org.example.newsweb.entity.PrivateMessage;
import org.example.newsweb.vo.PrivateMessageVO;

import java.util.List;

@Mapper
public interface PrivateMessageMapper {

    @Insert("insert into private_messages(sender_id, receiver_id, content, is_read, created_time) " +
            "values(#{senderId}, #{receiverId}, #{content}, false, now())")
    void insertMessage(PrivateMessage message);

    @Select("select pm.id, pm.sender_id, u1.username as senderName, " +
            "pm.receiver_id, u2.username as receiverName, " +
            "pm.content, pm.is_read, pm.created_time " +
            "from private_messages pm " +
            "left join user u1 on pm.sender_id = u1.id " +
            "left join user u2 on pm.receiver_id = u2.id " +
            "where (pm.sender_id = #{userId} and pm.receiver_id = #{friendId}) " +
            "or (pm.sender_id = #{friendId} and pm.receiver_id = #{userId}) " +
            "order by pm.created_time desc " +
            "limit 20")
    List<PrivateMessageVO> getRecentMessages(@Param("userId") Long userId, @Param("friendId") Long friendId);

    @Select("select pm.id, pm.sender_id, u1.username as senderName, " +
            "pm.receiver_id, u2.username as receiverName, " +
            "pm.content, pm.is_read, pm.created_time " +
            "from private_messages pm " +
            "left join user u1 on pm.sender_id = u1.id " +
            "left join user u2 on pm.receiver_id = u2.id " +
            "where ((pm.sender_id = #{userId} and pm.receiver_id = #{friendId}) " +
            "or (pm.sender_id = #{friendId} and pm.receiver_id = #{userId})) " +
            "and pm.id < #{beforeId} " +
            "order by pm.created_time desc " +
            "limit 20")
    List<PrivateMessageVO> getMessagesBefore(@Param("userId") Long userId,
                                              @Param("friendId") Long friendId,
                                              @Param("beforeId") Long beforeId);

    @Delete("delete from private_messages " +
            "where (sender_id = #{userId} and receiver_id = #{friendId}) " +
            "or (sender_id = #{friendId} and receiver_id = #{userId})")
    void deleteMessagesBetween(@Param("userId") Long userId, @Param("friendId") Long friendId);

    @Select("select count(*) from private_messages " +
            "where receiver_id = #{userId} and sender_id = #{friendId} and is_read = false")
    int getUnreadCount(@Param("userId") Long userId, @Param("friendId") Long friendId);

    @Update("update private_messages set is_read = true " +
            "where sender_id = #{friendId} and receiver_id = #{userId} and is_read = false")
    void markAsRead(@Param("userId") Long userId, @Param("friendId") Long friendId);
}
