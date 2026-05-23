package com.lm.blogmanagement.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import com.lm.blogmanagement.mapper.AdminMapper;
import com.lm.blogmanagement.pojo.*;
import com.lm.blogmanagement.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class AdminServiceImpl implements AdminService {


    @Autowired
    private AdminMapper adminMapper;

    @Override
    public Admin getByUserName(String username) {
        Admin user = adminMapper.getByUserName(username);
        return user;
    }

    @Override
    public Admin getById(Integer adminId) {
        Admin a = adminMapper.getById(adminId);
        return  a;
    }

    @Override
    public void update(Admin admin) {
        adminMapper.update(admin);
    }

    @Override
    public void updatePwd(Integer adminId, String s) {
        adminMapper.updatePwd(adminId,s);
    }

    @Override
    public PageInfo<User> getUserList(UserQuery userQuery) {
        PageHelper.startPage(userQuery.getPage(), userQuery.getPageSize());
        List<User> userList = adminMapper.getUserList(userQuery);
        // 只在这里把密码置空，不影响任何业务
        for (User user : userList) {
            user.setPassword(null);
        }
        return new PageInfo<>(userList);
    }

    @Override
    public User getUserDetail(Integer id) {
        User user = adminMapper.getUserDetail(id);
        user.setPassword(null);
        return user;
    }

    @Override
    public void updateUser(User user) {
        adminMapper.updateUser(user);
    }

    @Override
    public void deleteByUserId(Integer id) {
        adminMapper.deleteByUserId(id);
    }

    @Override
    public PageInfo<Article> getArticleList(ArticleQuery articleQuery) {
        PageHelper.startPage(articleQuery.getPage(), articleQuery.getPageSize());
        List<Article> articles = adminMapper.getPage(articleQuery);
        return new PageInfo<>(articles);
    }

    @Override
    public List<Article> detail(Integer id) {
       return adminMapper.detail(id);
    }

    @Override
    public void addArticle(Article article) {
        adminMapper.addArticle(article);
    }

    @Override
    public void updateArticleStatus(ArticleDto articleDto) {
        adminMapper.updateArticleStatus(articleDto);
    }

    @Override
    public void updateArticle(ArticleUpdateDto articleUpdateDto ) {
        articleUpdateDto.setUpdateTime(LocalDateTime.now());
        adminMapper.updateArticle(articleUpdateDto);
    }

    @Override
    public void deleteByArticleId(Integer id) {
        adminMapper.deleteByArticleId(id);
    }

    @Override
    public List<Category> getCategoryList() {
        return  adminMapper.getCategoryList();
    }

    @Override
    public void addCategory(Category category) {
        adminMapper.addCategory(category);
    }

    @Override
    public void updateCategory(Category category) {
        adminMapper.updateCategory(category);
    }

    @Override
    public void deleteCategory(Integer id) {
        adminMapper.deleteCategory(id);
    }

    @Override
    public List<CategoryCount> getCategoryCount() {
        return  adminMapper.getCategoryCount();
    }

    @Override
    public List<Tag> getTagList() {
        return adminMapper.getTagLiat();
    }

    @Override
    public void addTag(Tag tag) {
        adminMapper.addTag(tag);
    }

    @Override
    public void updateTag(Tag tag) {
        adminMapper.updateTag(tag);
    }

    @Override
    public void deleteTag(Integer id) {
        adminMapper.deleteTag(id);
    }

    @Override
    public PageInfo<Comment> list(Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<Comment> comments = adminMapper.list();
        return new PageInfo<>(comments);
    }

    @Override
    public void deleteComment(Integer id) {
        adminMapper.deleteComment(id);
    }

}
