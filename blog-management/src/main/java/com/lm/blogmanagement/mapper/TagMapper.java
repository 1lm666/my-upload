package com.lm.blogmanagement.mapper;


import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.Tag;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TagMapper {

    List<Tag> list();

    List<Article> listArticles(Integer id);

    List<Integer> getTagIdsByArticleId(Integer articleId);

    void deleteByArticleId(Integer articleId);

    void insertArticleTag(Integer articleId, Integer tagId);
}
