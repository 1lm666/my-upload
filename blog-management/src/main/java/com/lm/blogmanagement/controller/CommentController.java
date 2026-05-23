package com.lm.blogmanagement.controller;


import com.lm.blogmanagement.Utils.JwtUtil;
import com.lm.blogmanagement.pojo.Comment;
import com.lm.blogmanagement.pojo.Result;
import com.lm.blogmanagement.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/comment")
@Tag(name = "评论相关接口", description = "评论管理")
public class CommentController {

    @Autowired
    private CommentService commentService;
    @GetMapping("/list/{articleid}")
    @Operation( summary = "文章下评论列表", description = "获取文章下评论列表")
    public Result list(@PathVariable Integer articleid){
        log.info("获取文章下评论列表");
        List<Comment> comments = commentService.list(articleid);
        return Result.success(comments);
    }
    @PostMapping("/add")
    @Operation( summary = "添加评论", description = "添加评论")
    public Result add(@RequestBody Comment comment, HttpServletRequest request){
        log.info("添加评论");
        Integer userId =JwtUtil.getUserId(request.getHeader("Authorization"));
        comment.setUserId(userId);
        commentService.add(comment);
        return Result.success();
    }
    @DeleteMapping("/delete/{id}")
    @Operation( summary = "删除评论", description = "只能删除本人评论")
    public Result delete(@PathVariable Integer id, HttpServletRequest request){
        log.info("删除评论");
        Integer userId =JwtUtil.getUserId(request.getHeader("Authorization"));
        commentService.delete(id,userId);
        return Result.success();
    }
}
