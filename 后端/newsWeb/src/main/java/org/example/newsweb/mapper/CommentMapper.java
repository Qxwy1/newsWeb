package org.example.newsweb.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.newsweb.entity.Comment;
import org.example.newsweb.vo.CommentVO;

import java.util.List;

@Mapper
public interface CommentMapper {
    @Insert("insert into comments(news_id,user_id,parent_id,root_id,content,created_time) " +
            "values(#{newsId} ,#{userId} ,#{parentId} ,#{rootId},#{content},#{createTime})")
    void addComment(Comment comment);

    @Select("select * from comments where news_id = #{newsId} and parent_id is null")
    List<CommentVO> getOneListComments(Long newsId);

    @Select("select * from comments where parent_id = #{id} and news_id = #{newsId} and root_id = #{rootId} ")
    List<CommentVO> getTwoComments(CommentVO commentVO);
    @Select("select * from comments where parent_id = #{id} ")
    List<CommentVO> getChild(CommentVO commentVO);

    @Delete("delete from comments where id = #{commentId} or parent_id = #{commentId}")
    void deleteByCommentId(Long commentId);
}
