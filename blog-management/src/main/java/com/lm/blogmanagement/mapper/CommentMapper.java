package com.lm.blogmanagement.mapper;


import com.lm.blogmanagement.pojo.Comment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CommentMapper {

    List<Comment> list(Integer articleid);

    void add(Comment comment);


    Comment getById(Integer id);

    void delete(Integer id);
}
