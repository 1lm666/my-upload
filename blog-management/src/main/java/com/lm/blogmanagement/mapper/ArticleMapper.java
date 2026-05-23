package com.lm.blogmanagement.mapper;


import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.ArticleQuery;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ArticleMapper {

    List<Article> selectArticlePage(ArticleQuery articleQuery);

    Article getById(Integer id);

    List<Article> hot();

    void increaseViewCount(Integer id);

    void likeArticle(Integer id);

    void insert(Article article);

    void update(Article article);

    void delete(Integer id);

    List<Integer> getCategoryIdsByArticleId(Integer articleId);

    void deleteArticleCategory(Integer articleId);

    void insertArticleCategory(Integer articleId, Integer categoryId);
}
