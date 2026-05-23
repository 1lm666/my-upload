package com.lm.blogmanagement.service.impl;


import com.lm.blogmanagement.mapper.CommentMapper;
import com.lm.blogmanagement.pojo.Comment;
import com.lm.blogmanagement.service.CommentService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;
    @Resource
    private RedisTemplate redisTemplate;

    @Override
    public List<Comment> list(Integer articleid) {
        String key = "cache:comment:"+articleid;
        //1.查询缓存
        List<Comment> commentKey = (List<Comment>) redisTemplate.opsForValue().get(key);
        //2.缓存命中，直接返回
        if (commentKey != null && !commentKey.isEmpty()){
            return commentKey;
        }
        //3.未命中，查询数据库
        List<Comment> commentList = commentMapper.list(articleid);
        //4.写入缓存
        redisTemplate.opsForValue().set(key,commentList,2, TimeUnit.MINUTES);
        //5.返回
        return commentList;
    }

    @Override
    public void add(Comment comment) {
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.add(comment);
        // 清除缓存
        String key = "cache:comment:" + comment.getArticleId();
        redisTemplate.delete(key);
    }

    @Override
    public void delete(Integer id, Integer userId) {
        Comment comment =commentMapper.getById(id);
        if(comment == null){
            throw new RuntimeException("评论不存在");
        }
        if(!comment.getUserId().equals(userId)){
            throw new RuntimeException("没有权限");
        }
        commentMapper.delete(id);
    }


}
