package org.example.newsweb.mapper;

import org.apache.ibatis.annotations.*;
import org.example.newsweb.dto.NewsDTO;
import org.example.newsweb.entity.News;

import java.util.List;

@Mapper
public interface NewsMapper {
    @Select("select * from news")
    List<News> getAll();

    @Select("select * from news where id = #{id} ")
    News getById(Long id);

    @Insert("insert into news(user_id,title,content,image,category,created_time) values(#{userId} ,#{title} ,#{content} ,#{image} ,#{category} ,#{createdTime} )")
    Boolean InsertNew(NewsDTO newsDTO);
    @Select("select * from news where user_id = #{userId} ")
    List<News> getByAccount(String userId);
    @Delete("delete from news where id = #{id}")
    Boolean deleteNewsById(Long id);

    @Update("update news set title = #{title} ,content = #{content} ,image = #{image} ,category = #{category} " +
            "where id = #{id} ")
    Boolean updateNews(News news);
    @Update("update news set like_count = like_count -1 where id = #{newsId} ")
    void deleteLike(Long newsId);
    @Update("update news set like_count = like_count +1 where id = #{newsId} ")
    void addLike(Long newsId);
}
