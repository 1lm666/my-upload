package com.lm.blogmanagement.pojo;

import lombok.Data;

@Data
public class ArticleDto {
    private Integer id;
    private Integer status;//0-草稿，1-发布.2-下架
}
