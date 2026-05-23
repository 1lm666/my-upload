package com.lm.blogmanagement.service.impl;

import com.github.pagehelper.Page;
import com.lm.blogmanagement.mapper.CategoryMapper;
import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.Category;
import com.lm.blogmanagement.service.CategoryService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;
    @Resource
    private RedisTemplate redisTemplate;
    @Override
    public List<Category> list() {
        String key = "cache:category";
        //1.查询缓存
        List<Category> categoryKey = (List<Category>) redisTemplate.opsForValue().get(key);
        //2.缓存命中，直接返回
        if (categoryKey != null && !categoryKey.isEmpty()){
            return categoryKey;
        }
        //3.未命中，查询数据库
        List<Category> categoryList = categoryMapper.list();
        //4.写入缓存
        redisTemplate.opsForValue().set(key,categoryList,30, TimeUnit.MINUTES);

        return categoryList;
    }

    @Override
    public Page<Article> getById(Integer id, Integer page, Integer pageSize) {
        return categoryMapper.getById(id, page, pageSize);
    }
}
