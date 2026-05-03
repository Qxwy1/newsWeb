package org.example.newsweb.mapper;

import org.apache.ibatis.annotations.*;
import org.example.newsweb.dto.NewsDTO;
import org.example.newsweb.entity.News;
import org.example.newsweb.vo.NewsVO;

import java.util.List;

@Mapper
public interface NewsMapper {
    /* 分页查询 */
    @Select("select * from news order by created_time desc limit #{offset}, #{limit}")
    List<News> getAll(@Param("offset") int offset, @Param("limit") int limit);

    @Select("select count(*) from news")
    int countAll();

    @Select("select * from news where id = #{id} ")
    News getById(Long id);

    @Select("SELECT n.*, " +
            "CASE WHEN ul.email IS NOT NULL THEN TRUE ELSE FALSE END as likeOrNot " +
            "FROM news n " +
            "LEFT JOIN user_likes ul ON n.id = ul.news_id AND ul.email = #{email} " +
            "order by n.created_time desc " +
            "limit #{offset}, #{limit}")
    List<NewsVO> getAllWithLikeStatus(String email, @Param("offset") int offset, @Param("limit") int limit);

    /* 预留：按ID查询单篇文章并附点赞状态 */
    @Select("SELECT n.*, " +
            "CASE WHEN ul.email IS NOT NULL THEN TRUE ELSE FALSE END as likeOrNot " +
            "FROM news n " +
            "LEFT JOIN user_likes ul ON n.id = ul.news_id AND ul.email = #{email} " +
            "WHERE n.id = #{id}")
    NewsVO getByIdWithLikeStatus(Long id, String email);

    @Insert("insert into news(email,username,title,content,image,category,created_time) values(#{email},#{username},#{title},#{content},#{image},#{category},#{createdTime})")
    Boolean InsertNew(NewsDTO newsDTO);

    @Select("select * from news where email = #{email} order by created_time desc")
    List<News> getByAccount(String email);

    @Delete("delete from news where id = #{id} and email = #{email}")
    Boolean deleteNewsById(Long id, String email);

    @Update("update news set title = #{title}, content = #{content}, image = #{image}, category = #{category} " +
            "where id = #{id} and email = #{email}")
    Boolean updateNews(News news);

    @Update("update news set like_count = like_count - 1 where id = #{newsId}")
    void deleteLike(Long newsId);

    @Update("update news set like_count = like_count + 1 where id = #{newsId}")
    void addLike(Long newsId);

    @Select("SELECT n.*, " +
            "CASE WHEN ul.email IS NOT NULL THEN TRUE ELSE FALSE END as likeOrNot " +
            "FROM news n " +
            "LEFT JOIN user_likes ul ON n.id = ul.news_id AND ul.email = #{email} " +
            "WHERE n.title LIKE CONCAT('%', #{title}, '%') " +
            "order by n.created_time desc " +
            "limit #{offset}, #{limit}")
    List<NewsVO> getByTitle(String title, String email, @Param("offset") int offset, @Param("limit") int limit);

    @Select("select count(*) from news where title LIKE CONCAT('%', #{title}, '%')")
    int countByTitle(String title);
}
