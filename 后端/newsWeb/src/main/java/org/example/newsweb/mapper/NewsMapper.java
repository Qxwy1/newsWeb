package org.example.newsweb.mapper;

import org.apache.ibatis.annotations.*;
import org.example.newsweb.dto.NewsDTO;
import org.example.newsweb.entity.News;
import org.example.newsweb.vo.NewsVO;

import java.util.List;

@Mapper
public interface NewsMapper {
    @Select("select * from news")
    List<News> getAll();

    @Select("select * from news where id = #{id} ")
    News getById(Long id);

    // 查询所有新闻（包含当前用户的点赞状态）
    @Select("SELECT n.*, " +
            "CASE WHEN ul.email IS NOT NULL THEN TRUE ELSE FALSE END as likeOrNot " +
            "FROM news n " +
            "LEFT JOIN user_likes ul ON n.id = ul.news_id AND ul.email = #{email}")
    List<NewsVO> getAllWithLikeStatus(String email);

    // 根据ID查询新闻（包含当前用户的点赞状态）
    @Select("SELECT n.*, " +
            "CASE WHEN ul.email IS NOT NULL THEN TRUE ELSE FALSE END as likeOrNot " +
            "FROM news n " +
            "LEFT JOIN user_likes ul ON n.id = ul.news_id AND ul.email = #{email} " +
            "WHERE n.id = #{id}")
    NewsVO getByIdWithLikeStatus(Long id,String email);
    @Insert("insert into news(email,username,title,content,image,category,created_time) values(#{email},#{username}  ,#{title} ,#{content} ,#{image} ,#{category} ,#{createdTime} )")
    Boolean InsertNew(NewsDTO newsDTO);
    @Select("select * from news where email = #{email} ")
    List<News> getByAccount(String email);
    @Delete("delete from news where id = #{id}")
    Boolean deleteNewsById(Long id);

    @Update("update news set title = #{title} ,content = #{content} ,image = #{image} ,category = #{category} " +
            "where id = #{id} ")
    Boolean updateNews(News news);
    @Update("update news set like_count = like_count -1 where id = #{newsId} ")
    void deleteLike(Long newsId);
    @Update("update news set like_count = like_count +1 where id = #{newsId} ")
    void addLike(Long newsId);

    @Select("SELECT n.*, " +
            "CASE WHEN ul.email IS NOT NULL THEN TRUE ELSE FALSE END as likeOrNot " +
            "FROM news n " +
            "LEFT JOIN user_likes ul ON n.id = ul.news_id AND ul.email = #{email} " +
            "WHERE n.title LIKE CONCAT('%', #{title}, '%')")
    List<NewsVO> getByTitle(String title);
}
