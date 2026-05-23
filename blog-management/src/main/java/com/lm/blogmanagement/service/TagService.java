package com.lm.blogmanagement.service;


import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.Tag;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface TagService {
    List<Tag> list();

    List<Article> listArticles(Integer id);

    List<Integer> getTagIdsByArticleId(Integer articleId);

    void saveArticleTags(Integer articleId, List<Integer> tagIds);
}
