package org.example.newsweb.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.newsweb.entity.User;

@Mapper
public interface UserMapper {
    @Select("select * from user where id = #{id} ")
    public User getUserById(Long id);

    @Select("select * from user where email = #{email} ")
    User getPasswordByEmail(String email);

    @Insert("insert into user(email, password, username, create_time) values(#{email} ,#{password} ,#{username}, #{createTime}  )")
    void insertUser(User user);
    @Select("select * from user where email = #{email} ")
    User findByUserEmail(String email);
    @Select("select * from user where email = #{email} ")
    User getByEmail(String email);
    @Update("update user set username = #{username} ,sex = #{sex} ,introduction = #{introduction} " +
            "where email = #{email} ")
    Boolean update(User user);
}
