package com.lm.blogmanagement.service;


import com.github.pagehelper.Page;
import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.Category;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CategoryService {

    List<Category> list();

    Page<Article> getById(Integer id, Integer page, Integer pageSize);
}
