package org.example.newsweb.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.newsweb.control.NewsLike;
import org.example.newsweb.entity.UserLikes;
@Mapper
public interface NewsLikeMapper {
    @Select("select * from user_likes where email = #{email} and news_id = #{newsId} ")
    UserLikes getLike(UserLikes userLikes);

    @Delete("delete from user_likes where email = #{email} and news_id = #{newsId} ")
    void delete(UserLikes userLikes);

    @Insert("insert into user_likes(email, news_id) values (#{email}, #{newsId})")
    void Insert(UserLikes userLikes);
}
