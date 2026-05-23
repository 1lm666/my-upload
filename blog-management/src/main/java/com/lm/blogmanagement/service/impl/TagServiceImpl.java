package com.lm.blogmanagement.service.impl;


import com.lm.blogmanagement.mapper.TagMapper;
import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.Tag;
import com.lm.blogmanagement.service.TagService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class TagServiceImpl implements TagService {
    @Autowired
    private TagMapper tagMapper;
    @Resource
    private RedisTemplate redisTemplate;
    @Override
    public List<Tag> list() {
        String key = "cache:tag";
        //1.查询缓存
        List<Tag> cacheTag = (List<Tag>) redisTemplate.opsForValue().get(key);
       //2.缓存存在,返回
        if (cacheTag != null && !cacheTag.isEmpty()) {
            return cacheTag;
        }
        //3.缓存不存在,查询数据库
        List<Tag> tag = tagMapper.list();
        //4.写入缓存
        redisTemplate.opsForValue().set(key, tag,20, TimeUnit.MINUTES);
        //5.返回
        return tag;
    }

    @Override
    public List<Article> listArticles(Integer id) {
        List<Article> a = tagMapper.listArticles(id);
        return a;
    }

    @Override
    public List<Integer> getTagIdsByArticleId(Integer articleId) {
        return tagMapper.getTagIdsByArticleId(articleId);
    }

    @Override
    @Transactional
    public void saveArticleTags(Integer articleId, List<Integer> tagIds) {
        // 先删除旧的关联
        tagMapper.deleteByArticleId(articleId);
        // 再插入新的关联
        if (tagIds != null && !tagIds.isEmpty()) {
            for (Integer tagId : tagIds) {
                tagMapper.insertArticleTag(articleId, tagId);
            }
        }
    }
}
