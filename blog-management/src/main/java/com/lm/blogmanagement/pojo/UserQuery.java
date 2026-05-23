package com.lm.blogmanagement.pojo;

import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class UserQuery {
    private String username;
    private String nickname;
   @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime createTime;
   @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime updateTime;
   private Integer page = 1;
   private Integer pageSize = 10;
}
