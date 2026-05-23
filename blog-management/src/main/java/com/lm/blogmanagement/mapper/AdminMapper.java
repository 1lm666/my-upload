package com.lm.blogmanagement.mapper;


import com.lm.blogmanagement.pojo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AdminMapper {


    Admin getByUserName(String username);

    Admin getById(Integer adminId);

    void update(Admin admin);

    void updatePwd(Integer adminId, String s);

    List<User> getUserList(UserQuery userQuery);

    User getUserDetail(Integer id);

    void updateUser(User user);

    void deleteByUserId(Integer id);

    List<Article> getPage(ArticleQuery articleQuery);

    List<Article> detail(Integer id);

    void addArticle(Article article);

    void updateArticleStatus(ArticleDto articleDto);

    void updateArticle(ArticleUpdateDto articleDto );

    void deleteByArticleId(Integer id);

    List<Category> getCategoryList();

    void addCategory(Category category);

    void updateCategory(Category category);

    void deleteCategory(Integer id);

    List<CategoryCount> getCategoryCount();

    List<Tag> getTagLiat();

    void addTag(Tag tag);

    void updateTag(Tag tag);

    void deleteTag(Integer id);

    List<Comment> list();

    void deleteComment(Integer id);
}
