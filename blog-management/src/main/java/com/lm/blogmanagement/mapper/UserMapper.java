package com.lm.blogmanagement.mapper;


import com.lm.blogmanagement.pojo.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {


    User getByUserName(String username);


    void add(String username, String md5Password);

    User getById(Integer userId);

    void update(User user);

    void updatePwd(@Param("userId")Integer userId, @Param("password")String s);
}
