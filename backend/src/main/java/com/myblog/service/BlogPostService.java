package com.myblog.service;

import com.myblog.dto.BlogPostDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BlogPostService {
    BlogPostDto createPost(BlogPostDto postDto);
    BlogPostDto getPost(Long id);
    Page<BlogPostDto> getAllPosts(Pageable pageable);
    BlogPostDto updatePost(Long id, BlogPostDto postDto);
    void deletePost(Long id);
}