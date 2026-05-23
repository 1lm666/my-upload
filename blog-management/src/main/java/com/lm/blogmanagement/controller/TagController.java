package com.lm.blogmanagement.controller;


import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.Result;
import com.lm.blogmanagement.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/tag")
@Tag(name = "标签相关接口", description = "标签管理")
public class TagController {

    @Autowired
    private TagService tagService;

    @GetMapping("/list")
    @Operation(summary = "标签列表接口",description = "获取标签列表")
    public Result list() {
        log.info("获取标签列表");
        List<com.lm.blogmanagement.pojo.Tag> t = tagService.list();
        return Result.success(t);
    }

    @GetMapping("/{id}/articles")
    @Operation(summary = "标签下文章列表接口",description = "获取标签下文章列表")
    public Result listArticles(@PathVariable Integer id){
        log.info("获取标签下文章列表");
        List<Article> articles = tagService.listArticles(id);
        return Result.success(articles);
    }
}
