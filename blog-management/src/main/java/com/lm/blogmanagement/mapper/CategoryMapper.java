package com.lm.blogmanagement.mapper;


import com.github.pagehelper.Page;
import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CategoryMapper {

    List<Category> list();

    Page<Article> getById(Integer id, Integer page, Integer pageSize);
}
