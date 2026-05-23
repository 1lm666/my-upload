package com.lm.blogmanagement.service;

import com.lm.blogmanagement.pojo.User;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    User getByUserName(String username);

    void register(String username, String password);

    User getById(Integer userId);

    void update(User user);

    void updatePwd(Integer userId, String s);
}
