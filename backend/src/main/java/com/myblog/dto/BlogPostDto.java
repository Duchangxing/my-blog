package com.myblog.dto;

import com.myblog.model.User;
import com.myblog.model.Visibility;
import lombok.Data;

@Data
public class BlogPostDto {
    private Long id;
    private String title;
    private String content;
    private Visibility visibility;
    private Long authorId;
    private String authorName;
    private User author;
    private Boolean isLiked;
    private Integer likeCount;
    private String createTime;
    private String updateTime;
}