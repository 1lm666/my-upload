package com.lm.blogmanagement.pojo;


import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class Article {
    private Integer id;
    private String title;
    private String content;
    private String summary;
    private Integer authorId;
    private String authorName;
    private Integer categoryId;
    private String categoryName;
    private Integer status;
    private Integer viewCount;
    private Integer likeCount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
    private Long expireTime;
    private List<Integer> tagIds;
    private List<String> tagNames;
    private List<Integer> categoryIds;
    private List<String> categoryNames;
}
