package com.lm.blogmanagement.service;


import com.github.pagehelper.PageInfo;
import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.ArticleQuery;
import com.lm.blogmanagement.pojo.Result;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ArticleService {

    PageInfo<Article> getPage(ArticleQuery articleQuery);

    Article detail(Integer id);

    List<Article> hot();

    void likeArticle(Integer id);

    Result queryById(Integer id);

    void addArticle(Article article, List<Integer> categoryIds, List<Integer> tagIds);

    void updateArticle(Article article, Integer userId, List<Integer> categoryIds, List<Integer> tagIds);

    void deleteArticle(Integer id, Integer userId);

    void auditArticle(Integer id, Integer status);
}
