package com.lm.blogmanagement.service.impl;

import com.lm.blogmanagement.Utils.Md5Util;
import com.lm.blogmanagement.mapper.UserMapper;
import com.lm.blogmanagement.pojo.User;
import com.lm.blogmanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    @Override
    public User getByUserName(String username) {
        User user = userMapper.getByUserName(username);
        return user;
    }

    @Override
    public void register(String username, String password) {
        //加密密码
        String md5Password = Md5Util.md5(password);
         userMapper.add(username, md5Password);

    }

    @Override
    public User getById(Integer userId) {
        User user = userMapper.getById(userId);
        return user;
    }

    @Override
    public void update(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
    }

    @Override
    public void updatePwd(Integer userId, String s) {
        userMapper.updatePwd(userId,s);
    }
}
