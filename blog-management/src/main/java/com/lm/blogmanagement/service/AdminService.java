package com.lm.blogmanagement.service;


import com.github.pagehelper.PageInfo;
import com.lm.blogmanagement.pojo.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface AdminService {
    Admin getByUserName(String username);

    Admin getById(Integer adminId);

    void update(Admin admin);

    void updatePwd(Integer adminId, String s);


    PageInfo<User> getUserList(UserQuery userQuery);

    User getUserDetail(Integer id);

    void updateUser(User user);

    void deleteByUserId(Integer id);

    PageInfo<Article> getArticleList(ArticleQuery articleQuery);

    List<Article> detail(Integer id);

    void addArticle(Article article);

    void updateArticleStatus(ArticleDto articleDto);

    void updateArticle(ArticleUpdateDto articleUpdateDto);

    void deleteByArticleId(Integer id);

    List<Category> getCategoryList();

    void addCategory(Category category);

    void updateCategory(Category category);

    void deleteCategory(Integer id);

    List<CategoryCount> getCategoryCount();

    List<Tag> getTagList();

    void addTag(Tag tag);

    void updateTag(Tag tag);

    void deleteTag(Integer id);

    PageInfo<Comment> list(Integer page, Integer pageSize);

    void deleteComment(Integer id);
}
