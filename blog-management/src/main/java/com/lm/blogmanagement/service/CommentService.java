package com.lm.blogmanagement.service;


import com.lm.blogmanagement.pojo.Comment;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CommentService {

    List<Comment> list(Integer articleid);

    void add(Comment comment);


    void delete(Integer id, Integer userId);
}
