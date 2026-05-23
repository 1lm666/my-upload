package com.lm.blogmanagement.controller;


import com.github.pagehelper.Page;
import com.lm.blogmanagement.pojo.Article;
import com.lm.blogmanagement.pojo.Category;
import com.lm.blogmanagement.pojo.Result;
import com.lm.blogmanagement.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "分类相关接口", description = "分类管理")
@Slf4j
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    @Operation(summary = "分类列表", description = "获取分类列表")
    public Result list(){
        log.info("获取分类列表");
        List<Category> c= categoryService.list();
        return Result.success(c);
    }
    @GetMapping("/detail/{id}")
    @Operation(summary = "同分类的文章", description = "获取同分类下的文章")
    public Result detil (@PathVariable Integer id,
                         @RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("获取同分类下的文章");
        Page<Article> p = categoryService.getById(id, page, pageSize);
        return Result.success(p);
    }
}
