package com.lm.blogmanagement.controller;


import com.lm.blogmanagement.Utils.JwtUtil;
import com.github.pagehelper.PageInfo;
import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.ArticleQuery;
import com.lm.blogmanagement.pojo.Result;
import com.lm.blogmanagement.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/article")
@Slf4j
@Tag(name = "文章管理", description = "文章相关接口")
public class ArticleController {

    @Autowired
    private ArticleService articleService;
    @GetMapping("/list")
    @Operation(summary = "文章分页列表", description = "获取文章分页列表")
    public Result list(ArticleQuery articleQuery) {
        log.info("获取文章列表");
        PageInfo<Article> articles = articleService.getPage(articleQuery);
        return Result.success(articles);
   }

   @GetMapping("/detail/{id}")
    @Operation(summary = "文章详情", description = "获取文章详情")
    public Result detail(@PathVariable Integer id){
        log.info("获取文章详情");
        return articleService.queryById(id);
   }
  /*  @GetMapping("/detail/{id}")
    @Operation(summary = "文章详情", description = "获取文章详情")
    public Result detail(@PathVariable Integer id){
        log.info("获取文章详情");
        Article article = articleService.detail(id);
        return Result.success(article);
    } */
   @GetMapping("/hot")
    @Operation(summary = "热门文章列表", description = "获取热门文章列表")
    public Result hot(){
        log.info("获取热门文章列表");
        List<Article> articles = articleService.hot();
        return Result.success(articles);
   }
   @PostMapping("/like")
    @Operation(summary = "文章点赞", description = "文章点赞")
    public Result likeArticle(@RequestParam Integer id){
        log.info("文章点赞");
        articleService.likeArticle(id);
        return Result.success();
   }

}
