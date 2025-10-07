package com.myblog.utils;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

@Component
public class RedisUtils {
    private static final String BLOG_LIKE_KEY = "blog:like:";
    private static final String USER_LIKE_KEY = "user:like:";

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    // 获取博客点赞数
    public Long getBlogLikeCount(Long blogId) {
        String count = (String) redisTemplate.opsForValue().get(BLOG_LIKE_KEY + blogId);
        return count == null ? 0L : Long.parseLong(count);
    }

    // 判断用户是否点赞
    public boolean isUserLiked(Long userId, Long blogId) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(USER_LIKE_KEY + blogId, String.valueOf(userId)));
    }

    // 用户点赞
    public void like(Long userId, Long blogId) {
        String blogLikeKey = BLOG_LIKE_KEY + blogId;
        String userLikeKey = USER_LIKE_KEY + blogId;

        if (isUserLiked(userId, blogId)) {
            // 取消点赞
            redisTemplate.opsForSet().remove(userLikeKey, String.valueOf(userId));
            redisTemplate.opsForValue().decrement(blogLikeKey);
        } else {
            // 添加点赞
            redisTemplate.opsForSet().add(userLikeKey, String.valueOf(userId));
            redisTemplate.opsForValue().increment(blogLikeKey);
        }
    }

    // 初始化博客点赞数
    public void initBlogLike(Long blogId, Long likeCount) {
        String key = BLOG_LIKE_KEY + blogId;
        if (!Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            redisTemplate.opsForValue().set(key, String.valueOf(likeCount));
        }
    }
}