package com.myblog.controller;

import com.myblog.dto.BlogPostDto;
import com.myblog.model.User;
import com.myblog.service.BlogPostService;
import com.myblog.utils.RedisUtils;
import com.myblog.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class BlogPostController {

    private final BlogPostService blogPostService;
    private final RedisUtils redisUtils;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BlogPostDto> createPost(@RequestBody BlogPostDto postDto) {
        // 强制设置作者为当前用户，防止伪造
        User currentUser = SecurityUtils.getCurrentUser();
        postDto.setAuthor(currentUser);
        return ResponseEntity.ok(blogPostService.createPost(postDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BlogPostDto> getPost(@PathVariable Long id) {
        BlogPostDto post = blogPostService.getPost(id);
        if (post != null) {
            Optional<Long> userIdOpt = SecurityUtils.getCurrentUserId();
            if (userIdOpt.isPresent()) {
                Long userId = userIdOpt.get();
                post.setIsLiked(redisUtils.isUserLiked(userId, id));
            } else {
                post.setIsLiked(false);
            }
            post.setLikeCount(redisUtils.getBlogLikeCount(id) == null ? 0 : redisUtils.getBlogLikeCount(id).intValue());
        }
        return ResponseEntity.ok(post);
    }

    @GetMapping
    public ResponseEntity<Page<BlogPostDto>> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<BlogPostDto> posts = blogPostService.getAllPosts(
            PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"))
        );
        // 填充点赞信息
        Optional<Long> userIdOpt = SecurityUtils.getCurrentUserId();
        if (posts != null && posts.getContent() != null) {
            posts.getContent().forEach(post -> {
                post.setLikeCount(redisUtils.getBlogLikeCount(post.getId()) == null ? 0 : redisUtils.getBlogLikeCount(post.getId()).intValue());
                if (userIdOpt.isPresent()) {
                    post.setIsLiked(redisUtils.isUserLiked(userIdOpt.get(), post.getId()));
                } else {
                    post.setIsLiked(false);
                }
            });
        }
        return ResponseEntity.ok(posts);
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<Map<String, Object>> likePost(@PathVariable Long id) {
        Optional<Long> userIdOpt = SecurityUtils.getCurrentUserId();
        if (!userIdOpt.isPresent()) {
            // 未登录用户禁止点赞
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Unauthorized: Please login first.");
            return ResponseEntity.status(401).body(error);
        }
        Long userId = userIdOpt.get();
        redisUtils.like(userId, id);
        Map<String, Object> result = new HashMap<>();
        result.put("likeCount", redisUtils.getBlogLikeCount(id));
        result.put("isLiked", redisUtils.isUserLiked(userId, id));
        return ResponseEntity.ok(result);
    }
}