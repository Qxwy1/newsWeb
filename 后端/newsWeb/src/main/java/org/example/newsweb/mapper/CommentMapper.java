package org.example.newsweb.mapper;

import org.apache.ibatis.annotations.*;
import org.example.newsweb.entity.Comment;
import org.example.newsweb.vo.CommentVO;

import java.util.List;

@Mapper
public interface CommentMapper {
    @Insert("insert into comments(news_id, user_id, parent_id, root_id, content, created_time) " +
            "values(#{newsId}, #{userId}, #{parentId}, #{rootId}, #{content}, #{createdTime})")
    void addComment(Comment comment);

    @Select("select c.*, u.username from comments c " +
            "left join user u on c.user_id = u.id " +
            "where c.news_id = #{newsId} and c.parent_id is null " +
            "order by c.created_time desc")
    List<CommentVO> getOneListComments(Long newsId);

    /* 预留：按根评论+新闻ID查询二级回复，当前前端未使用 */
    @Select("select c.*, u.username from comments c " +
            "left join user u on c.user_id = u.id " +
            "where c.parent_id = #{id} and c.news_id = #{newsId} and c.root_id = #{rootId}")
    List<CommentVO> getTwoComments(CommentVO commentVO);

    @Select("select c.*, u.username from comments c " +
            "left join user u on c.user_id = u.id " +
            "where c.parent_id = #{id}")
    List<CommentVO> getChild(CommentVO commentVO);

    @Select("select * from comments where id = #{id}")
    Comment getById(Long id);

    /* 使用递归CTE删除评论及其所有深层子孙回复，避免仅删两层导致孤儿数据 */
    @Delete("WITH RECURSIVE cte AS ( " +
            "  SELECT id FROM comments WHERE id = #{commentId} " +
            "  UNION ALL " +
            "  SELECT c.id FROM comments c INNER JOIN cte ON c.parent_id = cte.id " +
            ") " +
            "DELETE FROM comments WHERE id IN (SELECT id FROM cte)")
    void deleteByCommentId(Long commentId);
}
