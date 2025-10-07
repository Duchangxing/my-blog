package com.myblog.service.impl;

import com.myblog.dto.BlogPostDto;
import com.myblog.model.BlogPost;
import com.myblog.model.User;
import com.myblog.model.Visibility;
import com.myblog.repository.BlogPostRepository;
import com.myblog.repository.UserRepository;
import com.myblog.service.CacheService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import java.util.concurrent.TimeUnit;
import com.myblog.service.BlogPostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class BlogPostServiceImpl implements BlogPostService {

    private final BlogPostRepository blogPostRepository;
    private final UserRepository userRepository;
    private final CacheService cacheService;

    @Override
    @Transactional
    public BlogPostDto createPost(BlogPostDto postDto) {
        User currentUser = getCurrentUser();

        BlogPost post = new BlogPost();
        post.setTitle(postDto.getTitle());
        post.setContent(postDto.getContent());
        post.setVisibility(postDto.getVisibility());
        post.setAuthor(currentUser);

        return convertToDto(blogPostRepository.save(post));
    }

    @Override
    @Cacheable(value = "blogPosts", key = "#id", unless = "#result == null")
    public BlogPostDto getPost(Long id) {
        String cacheKey = "post:" + id;
        BlogPostDto cachedPost = (BlogPostDto) cacheService.get(cacheKey);
        
        if (cachedPost != null) {
            return cachedPost;
        }

        BlogPost post = blogPostRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        
        User currentUser = getCurrentUser();
        if (!canUserAccessPost(post, currentUser)) {
            throw new IllegalArgumentException("You don't have permission to view this post");
        }

        BlogPostDto postDto = convertToDto(post);
        cacheService.put(cacheKey, postDto, 30, TimeUnit.MINUTES);
        return postDto;
    }

    @Override
    public Page<BlogPostDto> getAllPosts(Pageable pageable) {
        User currentUser = null;
        try {
            // 尝试获取当前登录用户，如果未登录则为 null
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            if (!"anonymousUser".equals(username)) {
                currentUser = userRepository.findByUsername(username).orElse(null);
            }
        } catch (Exception e) {
            // 如果获取用户信息失败，则视为未登录
            currentUser = null;
        }
        
        // 未登录用户只能看到公开的文章
        return blogPostRepository.findAccessiblePosts(currentUser, Collections.emptyList(), pageable)
                .map(this::convertToDto);
    }

    @Override
    @Transactional
    public BlogPostDto updatePost(Long id, BlogPostDto postDto) {
        BlogPost post = blogPostRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        User currentUser = getCurrentUser();
        if (!post.getAuthor().equals(currentUser)) {
            throw new IllegalArgumentException("You don't have permission to update this post");
        }

        post.setTitle(postDto.getTitle());
        post.setContent(postDto.getContent());
        post.setVisibility(postDto.getVisibility());

        return convertToDto(blogPostRepository.save(post));
    }

    @Override
    @Transactional
    public void deletePost(Long id) {
        BlogPost post = blogPostRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        User currentUser = getCurrentUser();
        if (!post.getAuthor().equals(currentUser)) {
            throw new IllegalArgumentException("You don't have permission to delete this post");
        }

        blogPostRepository.delete(post);
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Current user not found"));
    }

    private boolean canUserAccessPost(BlogPost post, User user) {
        switch (post.getVisibility()) {
            case PUBLIC:
                return true;
            case PRIVATE:
                return post.getAuthor().equals(user);
            case FRIENDS:
                // TODO: 实现好友关系检查
                return post.getAuthor().equals(user);
            default:
                return false;
        }
    }

    private BlogPostDto convertToDto(BlogPost post) {
        BlogPostDto dto = new BlogPostDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setVisibility(post.getVisibility());
        dto.setAuthorId(post.getAuthor().getId());
        dto.setAuthorName(post.getAuthor().getUsername());
        dto.setCreateTime(post.getCreateTime().toString());
        dto.setUpdateTime(post.getUpdateTime().toString());
        return dto;
    }
}