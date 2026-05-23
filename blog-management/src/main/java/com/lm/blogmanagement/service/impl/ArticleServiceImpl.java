package com.lm.blogmanagement.service.impl;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lm.blogmanagement.mapper.ArticleMapper;
import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.ArticleQuery;
import com.lm.blogmanagement.pojo.Result;
import com.lm.blogmanagement.service.ArticleService;
import com.lm.blogmanagement.service.TagService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
   private ArticleMapper articleMapper;

    @Autowired
    private TagService tagService;

    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private TaskExecutor taskExecutor;

    private static final String EMPTY_VALUE = "empty";
    private static final long LOGIC_EXPIRE_SECONDS = 30 * 60L;
    @Override
    public PageInfo<Article> getPage(ArticleQuery articleQuery) {
        String key = "cache:article:page:"
                + articleQuery.getPage()
                + ":" + articleQuery.getPageSize()
                + ":" + (articleQuery.getAuthorId() == null ? "0" : articleQuery.getAuthorId())
                + ":" + (articleQuery.getCategoryId() == null ? "0" : articleQuery.getCategoryId())
                + ":" + (articleQuery.getKeyword() == null ? "" : articleQuery.getKeyword());
        //1.查询缓存
        @SuppressWarnings("unchecked")
        List<Article> cachedList = (List<Article>) redisTemplate.opsForValue().get(key);
        //2.如果缓存存在，则直接返回
        if (cachedList != null && !cachedList.isEmpty()) {
            return new PageInfo<>(cachedList);
        }
        //3.缓存不存在，查询数据库
        PageHelper.startPage(articleQuery.getPage(), articleQuery.getPageSize());
        List<Article> query =  articleMapper.selectArticlePage(articleQuery);
        PageInfo<Article> pageInfo = new PageInfo<>(query);
        redisTemplate.opsForValue().set(key, query,30, TimeUnit.MINUTES);
        return pageInfo;
    }

    @Override
    public Article detail(Integer id) {
        articleMapper.increaseViewCount(id);
        Article a = articleMapper.getById(id);
        return a;
    }

    @Override
    public List<Article> hot() {
        String key = "cache:hot";
        String lockKey = "cache:lockHot";
        //1.查询缓存
        List<Article> cacheHot = (List<Article>) redisTemplate.opsForValue().get(key);
        //2.如果缓存存在，则直接返回
        if (cacheHot != null && !cacheHot.isEmpty()) {
            return cacheHot;
        }
        //3.缓存不存在，查询数据库
        Boolean lockOk = redisTemplate.opsForValue().setIfAbsent(lockKey, "lock", 5, TimeUnit.SECONDS);
        if (Boolean.TRUE.equals(lockOk)) {
            try {
                //4.一个进程查询数据库
                PageHelper.startPage(1, 10);
                List<Article> hot = articleMapper.hot();
                //5.将数据写入缓存
                if (hot != null && !hot.isEmpty()) {
                    redisTemplate.opsForValue().set(key, hot,30, TimeUnit.MINUTES);
                }
                return hot;
            } finally {
                // 释放锁
                redisTemplate.delete(lockKey);
            }
        } else {
            // 未获取到锁，等待后重新从缓存读取
            try {
                Thread.sleep(100);
                List<Article> cachedResult = (List<Article>) redisTemplate.opsForValue().get(key);
                if (cachedResult != null && !cachedResult.isEmpty()) {
                    return cachedResult;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            // 如果还是没有缓存数据，返回空列表
            return List.of();
        }
    }

    @Override
    public void likeArticle(Integer id) {
        Article article = articleMapper.getById(id);
        if(article == null){
            throw new RuntimeException("文章不存在");
        }
        articleMapper.likeArticle(id);
        
        // 清除相关缓存，确保点赞数实时更新
        // 清除文章详情缓存
        String articleKey = "cache:article" + id;
        redisTemplate.delete(articleKey);
        // 清除热门文章缓存
        String hotKey = "cache:hot";
        redisTemplate.delete(hotKey);
    }

    @Override
    public Result queryById(Integer id) {
        String key = "cache:article" + id;
        // 1. 查缓存
        Object obj = redisTemplate.opsForValue().get(key);

        // 2. 缓存不存在
        if (obj == null) {
            // 查数据库
            Article article = articleMapper.getById(id);
            if (article == null) {
                // 缓存空值 1分钟 防穿透
                redisTemplate.opsForValue().set(key, EMPTY_VALUE, 1, TimeUnit.MINUTES);
                return Result.error("文章不存在");
            }
            // 设置逻辑过期时间
            article.setExpireTime(System.currentTimeMillis() + LOGIC_EXPIRE_SECONDS * 1000);
            // 存入Redis：不设物理过期，靠逻辑过期
            redisTemplate.opsForValue().set(key, article);
            return Result.success(article);
        }

        // 3. 命中空值 防穿透
        if (EMPTY_VALUE.equals(obj)) {
            return Result.error("文章不存在");
        }

        // 4. 缓存存在，反序列化
        Article article;
        if (obj instanceof Article) {
            article = (Article) obj;
        } else if (obj instanceof Map) {
            article = objectMapper.convertValue(obj, Article.class);
        } else {
            return Result.error("缓存数据格式错误");
        }

        // 5. 逻辑过期判断
        if (article.getExpireTime() > System.currentTimeMillis()) {
            // 未过期，直接返回
            return Result.success(article);
        }

        // 已逻辑过期：异步更新缓存，解决缓存击穿
        String lockKey = "lock:article:" + id;
        // 加互斥锁，只允许一个线程更新
        Boolean lockOk = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, "lock", 5, TimeUnit.SECONDS);

        if (Boolean.TRUE.equals(lockOk)) {
            // 异步线程池 更新缓存
            taskExecutor.execute(() -> {
                try {
                    Article newArticle = articleMapper.getById(id);
                    if (newArticle != null) {
                        // 重新设置逻辑过期
                        newArticle.setExpireTime(System.currentTimeMillis() + LOGIC_EXPIRE_SECONDS * 1000);
                        redisTemplate.opsForValue().set(key, newArticle);
                    }
                } finally {
                    // 释放锁
                    redisTemplate.delete(lockKey);
                }
            });
        }

        // 不管更不更新，直接返回旧数据 → 不会击穿数据库
        return Result.success(article);
    }

    @Override
    public void addArticle(Article article, List<Integer> categoryIds, List<Integer> tagIds) {
        if (article.getTitle() == null || article.getTitle().trim().isEmpty()) {
            throw new RuntimeException("文章标题不能为空");
        }
        if (article.getContent() == null || article.getContent().trim().isEmpty()) {
            throw new RuntimeException("文章内容不能为空");
        }
        // 用户发布的文章强制为草稿状态，需要管理员审核
        article.setStatus(0);
        articleMapper.insert(article);
        // 保存分类关联
        saveArticleCategories(article.getId(), categoryIds);
        // 保存标签关联
        if (tagIds != null && !tagIds.isEmpty()) {
            tagService.saveArticleTags(article.getId(), tagIds);
        }
    }

    @Override
    public void updateArticle(Article article, Integer userId, List<Integer> categoryIds, List<Integer> tagIds) {
        Article existing = articleMapper.getById(article.getId());
        if (existing == null) {
            throw new RuntimeException("文章不存在");
        }
        if (!userId.equals(existing.getAuthorId())) {
            throw new RuntimeException("无权限修改此文章");
        }
        articleMapper.update(article);
        // 保存分类关联
        saveArticleCategories(article.getId(), categoryIds);
        // 保存标签关联
        tagService.saveArticleTags(article.getId(), tagIds);
        // 清除缓存
        String articleKey = "cache:article" + article.getId();
        redisTemplate.delete(articleKey);
        redisTemplate.delete("cache:hot");
    }

    @Override
    public void deleteArticle(Integer id, Integer userId) {
        Article existing = articleMapper.getById(id);
        if (existing == null) {
            throw new RuntimeException("文章不存在");
        }
        if (!userId.equals(existing.getAuthorId())) {
            throw new RuntimeException("无权限删除此文章");
        }
        articleMapper.delete(id);
        // 删除分类关联
        articleMapper.deleteArticleCategory(id);
        // 删除标签关联
        tagService.saveArticleTags(id, null);
        // 清除缓存
        String articleKey = "cache:article" + id;
        redisTemplate.delete(articleKey);
        redisTemplate.delete("cache:hot");
    }

    private void saveArticleCategories(Integer articleId, List<Integer> categoryIds) {
        // 先删除旧的关联
        articleMapper.deleteArticleCategory(articleId);
        // 再插入新的关联
        if (categoryIds != null && !categoryIds.isEmpty()) {
            for (Integer categoryId : categoryIds) {
                articleMapper.insertArticleCategory(articleId, categoryId);
            }
        }
    }

    @Override
    public void auditArticle(Integer id, Integer status) {
        Article existing = articleMapper.getById(id);
        if (existing == null) {
            throw new RuntimeException("文章不存在");
        }
        if (status == null || (status != 0 && status != 1)) {
            throw new RuntimeException("状态参数错误");
        }
        Article article = new Article();
        article.setId(id);
        article.setStatus(status);
        articleMapper.update(article);
        // 清除缓存
        String articleKey = "cache:article" + id;
        redisTemplate.delete(articleKey);
        redisTemplate.delete("cache:hot");
        // 清除文章列表缓存
        clearArticleListCache();
    }

    private void clearArticleListCache() {
        // 清除所有文章列表缓存
        Set<String> keys = redisTemplate.keys("cache:article:page:*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
