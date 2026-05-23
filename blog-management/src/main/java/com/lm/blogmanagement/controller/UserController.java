package com.lm.blogmanagement.controller;


import com.github.pagehelper.PageInfo;
import com.lm.blogmanagement.Utils.JwtUtil;
import com.lm.blogmanagement.Utils.Md5Util;
import com.lm.blogmanagement.mapper.ArticleMapper;
import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.ArticleQuery;
import com.lm.blogmanagement.pojo.Result;
import com.lm.blogmanagement.pojo.User;
import com.lm.blogmanagement.service.ArticleService;
import com.lm.blogmanagement.service.TagService;
import com.lm.blogmanagement.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.HashMap;
import java.util.Map;


@Tag(name = "用户管理", description = "用户相关接口")
@RestController
@RequestMapping("/user")
@Slf4j
@Validated
public class UserController {

   @Autowired
   private UserService userService;

   @Autowired
   private ArticleService articleService;

   @Autowired
   private ArticleMapper articleMapper;

   @Autowired
   private TagService tagService;
   

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "用户注册信息")
    public Result register(@Pattern(regexp = "^\\S{1,10}$") String username, @Pattern(regexp = "^\\S{5,12}$")String password) {
        User user = userService.getByUserName(username);
        if (user == null) {
            userService.register(username, password);
            log.info("用户注册成功");
            return Result.success();
        } else {
            return Result.error("用户已存在");
        }
    }


    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录信息")
    public Result login(@Pattern(regexp = "^\\S{1,10}$") String username, @Pattern(regexp = "^\\S{5,12}$")String password) {
        User user = userService.getByUserName(username);
        if (user == null) {
            return Result.error("用户不存在");
        }
        String md5Password = Md5Util.md5(password);
        if (user.getPassword().equals(md5Password)) {
                log.info("用户登录成功");
                Map<String, Object> claims = new HashMap<>();
                claims.put("userId", user.getId());
                claims.put("username", user.getUsername());
                claims.put("type", "user");
            String token = JwtUtil.generateToken(claims);
                return Result.success(token);
            } else {
                return Result.error("密码错误");
            }
        }

        @GetMapping("/info")
        @Operation(summary = "用户信息", description = "用户信息")
        public Result getUserInfo(HttpServletRequest  request){
          Integer userId = JwtUtil.getUserId(request.getHeader("Authorization"));
          User u = userService.getById(userId);
          u.setPassword(null);
          return  Result.success(u);
        }


        @PutMapping("/update")
        @Operation(summary = "用户信息修改", description = "用户信息修改")
        public Result updateUserInfo(@RequestBody User user,HttpServletRequest  request){
        Integer userId = JwtUtil.getUserId(request.getHeader("Authorization"));
        user.setId(userId);
        user.setPassword(null);
        user.setCreateTime(null);
        userService.update(user);
        return Result.success();
        }

        @PutMapping("/updatepwd")
        @Operation(summary = "用户密码修改",description = "密码修改")
        public Result updatePwd(@RequestBody Map<String, String> map,HttpServletRequest  request) {
            Integer userId = JwtUtil.getUserId(request.getHeader("Authorization"));
            String oldPwd = map.get("oldPassword");
            String newPwd = map.get("newPassword");
            if (oldPwd == null || newPwd == null) {
                log.info("密码不能为空");
                return Result.error("密码不能为空");
            }
            User u = userService.getById(userId);
            String md5Password = Md5Util.md5(oldPwd);
            if (!md5Password.equals(u.getPassword())) {
                 log.info("旧密码错误");
                 return Result.error("旧密码错误");
            }
         else{
             userService.updatePwd(userId, Md5Util.md5(newPwd));
             log.info("密码修改成功");
             return Result.success("密码修改成功");
            }

        }
        @PutMapping("/logout")
        @Operation(summary = "用户登出",description = "用户登出")
        public Result logOut(HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if(token == null || token.isEmpty()){
            log.info("token为空");
            return Result.error("用户未登录");
        }
        else {
            JwtUtil.removeToken(token);
            log.info("用户登出成功");
            return Result.success("登出成功");
        }
        }

        @GetMapping("/articles")
        @Operation(summary = "用户文章列表", description = "获取用户发布的文章列表")
        public Result getMyArticles(ArticleQuery articleQuery, HttpServletRequest request) {
            String token = request.getHeader("Authorization");
            log.info("获取用户文章列表, token: {}", token);
            Integer userId = JwtUtil.getUserId(token);
            log.info("获取用户文章列表, userId: {}", userId);
            articleQuery.setAuthorId(userId);
            log.info("文章查询条件: authorId={}, title={}, keyword={}", userId, articleQuery.getTitle(), articleQuery.getKeyword());
            PageInfo<Article> pageInfo = articleService.getPage(articleQuery);
            log.info("查询结果: 总记录数={}, 当前页数量={}", pageInfo.getTotal(), pageInfo.getList().size());
            return Result.success(pageInfo);
        }

        @GetMapping("/article/{id}")
        @Operation(summary = "用户文章详情", description = "获取用户自己的文章详情")
        public Result getMyArticleDetail(@PathVariable Integer id, HttpServletRequest request) {
            Integer userId = JwtUtil.getUserId(request.getHeader("Authorization"));
            log.info("获取用户文章详情, id: {}, userId: {}", id, userId);
            Result result = articleService.queryById(id);
            if (result.getCode() != 1) {
                return result;
            }
            Article article = (Article) result.getData();
            // 检查是否是作者本人
            if (!userId.equals(article.getAuthorId())) {
                return Result.error("无权限查看此文章");
            }
            // 获取文章分类
            List<Integer> categoryIds = articleMapper.getCategoryIdsByArticleId(id);
            article.setCategoryIds(categoryIds);
            // 获取文章标签
            List<Integer> tagIds = tagService.getTagIdsByArticleId(id);
            article.setTagIds(tagIds);
            return Result.success(article);
        }

        @PostMapping("/article")
        @Operation(summary = "用户发布文章", description = "用户发布新文章")
        public Result addArticle(@RequestBody Article article, HttpServletRequest request) {
            Integer userId = JwtUtil.getUserId(request.getHeader("Authorization"));
            article.setAuthorId(userId);
            articleService.addArticle(article, article.getCategoryIds(), article.getTagIds());
            log.info("用户发布文章成功, userId: {}, title: {}", userId, article.getTitle());
            return Result.success(article);
        }

        @PutMapping("/article")
        @Operation(summary = "用户编辑文章", description = "用户编辑自己的文章")
        public Result updateArticle(@RequestBody Article article, HttpServletRequest request) {
            Integer userId = JwtUtil.getUserId(request.getHeader("Authorization"));
            articleService.updateArticle(article, userId, article.getCategoryIds(), article.getTagIds());
            log.info("用户编辑文章成功, userId: {}, articleId: {}", userId, article.getId());
            return Result.success();
        }

        @DeleteMapping("/article/{id}")
        @Operation(summary = "用户删除文章", description = "用户删除自己的文章")
        public Result deleteArticle(@PathVariable Integer id, HttpServletRequest request) {
            Integer userId = JwtUtil.getUserId(request.getHeader("Authorization"));
            articleService.deleteArticle(id, userId);
            log.info("用户删除文章成功, userId: {}, articleId: {}", userId, id);
            return Result.success();
        }

    }


