package com.lm.blogmanagement.pojo;


import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class ArticleQuery {
    private String title;
    private Integer authorId;
    private Integer status;
    private Integer categoryId;
    private String keyword;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime createTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime updateTime;
    private Integer page = 1;
    private Integer pageSize = 10;
}
