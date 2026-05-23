package com.lm.blogmanagement.controller;


import com.github.pagehelper.PageInfo;
import com.lm.blogmanagement.Utils.JwtUtil;
import com.lm.blogmanagement.Utils.Md5Util;
import com.lm.blogmanagement.config.ThreadPoolConfig;
import com.lm.blogmanagement.pojo.*;
import com.lm.blogmanagement.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@Slf4j
@Tag(name = "管理员管理", description = "管理员相关接口")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private TaskExecutor taskExecutor;

    @PostMapping("/login")
    @Operation(summary = "管理员登录", description = "管理员登录信息")
    public Result login(String username, String password) {
        Admin admin = adminService.getByUserName(username);
        if (admin == null) {
            return Result.error("管理员不存在");
        }
        String md5Password = Md5Util.md5(password);
        if(md5Password.equals(admin.getPassword())){
            log.info("管理员成功登录");
            Map<String, Object> claims = new HashMap<>();
            claims.put("adminId", admin.getId());
            claims.put("username", admin.getUsername());
            claims.put("type", "admin");
            String token = JwtUtil.generateToken(claims);
            return Result.success(token);
        }
        else {
            return Result.error("密码错误");
        }
    }
    @GetMapping("/info")
    @Operation(summary = "管理员信息", description = "管理员信息")
    public Result getAdminInfo(HttpServletRequest request){
        Integer adminId =JwtUtil.getAdminId(request.getHeader("Authorization"));
        log.info("管理员信息获取成功");
        Admin a = adminService.getById(adminId);
        a.setPassword( null);
        return Result.success(a);
    }

    @PostMapping("/logout")
    @Operation(summary = "管理员登出", description = "管理员登出")
    public Result logout(HttpServletRequest  request){
        String token =request.getHeader("Authorization");
        if(token == null || token.isEmpty()){
            log.info("token为空");
            return Result.error("用户未登录");
        }else {
            JwtUtil.removeToken(token);
            log.info("管理员登出成功");
            return Result.success();
        }
    }
    @PutMapping("/update")
    @Operation(summary = "管理员信息修改", description = "管理员信息修改")
    public Result updateAdminInfo(@RequestBody Admin admin, HttpServletRequest request){
        Integer adminId = JwtUtil.getAdminId(request.getHeader("Authorization"));
        admin.setId(adminId);
        admin.setPassword(null);
        admin.setCreateTime(null);
        adminService.update(admin);
        return Result.success();
    }
    @PutMapping("/updatepwd")
    @Operation(summary = "管理员密码修改", description = "管理员密码修改")
    public Result updatePwd( @RequestBody Map<String, String> map, HttpServletRequest request){
        Integer adminId =JwtUtil.getAdminId(request.getHeader("Authorization"));
        String oldPassword = map.get("oldPassword");
        String newPassword = map.get("newPassword");
        if (oldPassword ==  null || newPassword == null){
            log.info("密码为空");
            return Result.error("密码为空");
        }
        Admin a = adminService.getById(adminId);
        if (!Md5Util.md5(oldPassword).equals(a.getPassword())){
            log.info("旧密码错误");
            return Result.error("旧密码错误");
        }
        adminService.updatePwd(adminId, Md5Util.md5(newPassword));
        log.info("密码修改成功");
        return Result.success("密码修改成功");
    }
    @GetMapping("/user/list")
    @Operation(summary = "用户列表", description = "获取用户列表")
    public Result getUserList(UserQuery userQuery){
        log.info("获取用户列表");
        PageInfo<User> users = adminService.getUserList(userQuery);
        return Result.success(users);
    }

    @GetMapping("/user/{id}")
    @Operation(summary = "用户详情", description = "获取用户详情")
    public Result getUserDetail(@PathVariable Integer id){
        log.info("获取用户详情");
        User user = adminService.getUserDetail(id);
        return Result.success(user);
    }
    @PutMapping("/user/update")
    @Operation(summary = "用户信息修改", description = "用户信息修改")
    public Result updateUserInfo(@RequestBody User user){
        adminService.updateUser(user);
        return Result.success();
    }
    @DeleteMapping("/user/delete/{id}")
    @Operation(summary = "用户删除", description = "用户删除")
    public Result deleteByUserId(@PathVariable Integer id){
        adminService.deleteByUserId(id);
        return Result.success();
    }

    @GetMapping("/article/list")
    @Operation(summary = "文章列表", description = "获取文章列表")
    public Result getArticleList(ArticleQuery articleQuery){
        log.info("获取文章列表");
        PageInfo<Article> articles = adminService.getArticleList(articleQuery);
        return Result.success(articles);
    }
    @GetMapping("/article/{id}")
    @Operation(summary = "文章详情", description = "获取文章详情")
    public Result getArticleDetail(@PathVariable Integer id){
        log.info("获取文章详情");
        List<Article> article =adminService.detail(id);
        return Result.success(article);
    }
    @PostMapping("/article/add")
    @Operation(summary = "文章添加", description = "添加文章")
    public Result addArticle(@RequestBody Article article){
        log.info("添加文章");
        Article article1 = new Article();
        article1.setViewCount(0);
        article1.setLikeCount(0);
        adminService.addArticle(article);
        return Result.success();
    }
    @PutMapping("/article/status")
    @Operation(summary = "文章状态修改", description = "修改文章状态")
    public Result updateArticleStatus(@RequestBody ArticleDto articleDto){
        log.info("修改文章状态");
        adminService.updateArticleStatus(articleDto);
        return Result.success();
    }
    @PutMapping("/article/update")
    @Operation(summary = "文章修改", description = "修改文章")
    public Result updateArticle(@RequestBody ArticleUpdateDto articleUpdateDto){
        log.info("修改文章");
        String key = "cache:article" + articleUpdateDto.getId();
        // 1. 第一次删除缓存（双删第一步）
        redisTemplate.delete(key);
        //2.更改文章
        adminService.updateArticle(articleUpdateDto);
        //3.延迟双删,异步延迟
        taskExecutor.execute(() -> {
            try {
                // 延迟 500 毫秒（根据你接口耗时调整，一般200~500ms）
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            // 4. 第二次删除缓存（双删第二步）
            redisTemplate.delete(key);
        });
        return Result.success();
    }
    @DeleteMapping("/article/delete/{id}")
    @Operation(summary = "文章删除", description = "文章删除")
    public Result deleteByArticleId(@PathVariable Integer id){
        log.info("删除文章");
        String key = "cache:article" + id;
        redisTemplate.delete(key);
        adminService.deleteByArticleId(id);
        taskExecutor.execute(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            redisTemplate.delete(key);
        });
        return Result.success();
    }

    @GetMapping("/category/list")
    @Operation(summary = "分类列表", description = "获取分类列表")
    public Result getCategoryList(){
        log.info("获取分类列表");
        List<Category> categories = adminService.getCategoryList();
        return Result.success(categories);
    }

    @PostMapping("/category/add")
    @Operation(summary = "分类添加", description = "添加分类")
    public Result addCategory(@RequestBody Category category){
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        adminService.addCategory(category);
        return Result.success();
    }

    @PutMapping("/category/update")
    @Operation(summary = "分类修改", description = "修改分类")
    public Result updateCategory(@RequestBody Category category){
        category.setUpdateTime(LocalDateTime.now());
        adminService.updateCategory(category);
        return Result.success();
    }
    @DeleteMapping("/category/delete/{id}")
    @Operation(summary = "分类删除", description = "分类删除")
    public Result deleteCategory(@PathVariable Integer id){
        adminService.deleteCategory(id);
        return Result.success();
    }
    @GetMapping("/category/count")
    @Operation(summary = "分类文章数量", description = "获取分类文章数量")
    public Result getCategoryCount(){
        log.info("获取分类文章数量");
        List<CategoryCount> categoryCounts = adminService.getCategoryCount();
        return Result.success(categoryCounts);
    }
    @GetMapping("/tag/list")
    @Operation(summary = "标签列表", description = "获取标签列表")
    public Result getTagList(){
        log.info("获取标签列表");
        List<com.lm.blogmanagement.pojo.Tag> tags = adminService.getTagList();
        return Result.success(tags);
    }
    @PostMapping("/tag/add")
    @Operation(summary = "标签添加", description = "添加标签")
    public Result addTag(@RequestBody com.lm.blogmanagement.pojo.Tag tag){
        tag.setCreateTime(LocalDateTime.now());
        tag.setUpdateTime(LocalDateTime.now());
        adminService.addTag(tag);
        return Result.success();
    }
    @PutMapping("/tag/update")
    @Operation(summary = "标签修改", description = "修改标签")
    public Result updateTag(@RequestBody com.lm.blogmanagement.pojo.Tag tag){
        tag.setUpdateTime(LocalDateTime.now());
        adminService.updateTag(tag);
        return Result.success();
    }
    @DeleteMapping("/tag/delete/{id}")
    @Operation(summary = "标签删除", description = "标签删除")
    public Result deleteTag(@PathVariable Integer id){
        adminService.deleteTag(id);
        return Result.success();
    }
    @GetMapping("/comment/list")
    @Operation(summary = "评论列表", description = "获取评论列表")
    public Result getCommentList(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer pageSize){
        log.info("获取评论列表");
        PageInfo<Comment> comments = adminService.list(page, pageSize);
        return Result.success(comments);
    }
    @DeleteMapping("/comment/delete/{id}")
    @Operation(summary = "评论删除", description = "评论删除")
    public Result deleteComment(@PathVariable Integer id){
        adminService.deleteComment(id);
        return Result.success();
    }
}

