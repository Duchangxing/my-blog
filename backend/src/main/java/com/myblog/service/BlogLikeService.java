package com.myblog.service;

import com.myblog.model.BlogLike;
import com.myblog.repository.BlogLikeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class BlogLikeService {
    private static final String BLOG_LIKE_KEY = "blog:like:";
    private static final String USER_LIKE_KEY = "user:like:";
    private static final long REDIS_EXPIRE_DAYS = 7;

    private final BlogLikeRepository blogLikeRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    @PostConstruct
    public void init() {
        // 应用启动时，从数据库加载点赞数据到Redis
        loadLikesFromDb();
    }

    private void loadLikesFromDb() {
        List<Object[]> likeCounts = blogLikeRepository.countLikesGroupByBlogId();
        for (Object[] result : likeCounts) {
            Long blogId = (Long) result[0];
            Long count = (Long) result[1];
            String key = BLOG_LIKE_KEY + blogId;
            redisTemplate.opsForValue().set(key, String.valueOf(count));
            redisTemplate.expire(key, REDIS_EXPIRE_DAYS, TimeUnit.DAYS);
        }
    }

    @Transactional
    public void likePost(Long userId, Long blogId) {
        String blogLikeKey = BLOG_LIKE_KEY + blogId;
        String userLikeKey = USER_LIKE_KEY + blogId;

        if (isUserLiked(userId, blogId)) {
            // 取消点赞
            blogLikeRepository.deleteByBlogIdAndUserId(blogId, userId);
            redisTemplate.opsForSet().remove(userLikeKey, String.valueOf(userId));
            redisTemplate.opsForValue().decrement(blogLikeKey);
        } else {
            // 添加点赞
            BlogLike blogLike = new BlogLike();
            blogLike.setBlogId(blogId);
            blogLike.setUserId(userId);
            blogLikeRepository.save(blogLike);
            redisTemplate.opsForSet().add(userLikeKey, String.valueOf(userId));
            redisTemplate.opsForValue().increment(blogLikeKey);
        }

        // 更新过期时间
        redisTemplate.expire(blogLikeKey, REDIS_EXPIRE_DAYS, TimeUnit.DAYS);
        redisTemplate.expire(userLikeKey, REDIS_EXPIRE_DAYS, TimeUnit.DAYS);
    }

    public boolean isUserLiked(Long userId, Long blogId) {
        String userLikeKey = USER_LIKE_KEY + blogId;
        Boolean exists = redisTemplate.opsForSet().isMember(userLikeKey, String.valueOf(userId));
        if (exists == null) {
            // 如果Redis中没有数据，从数据库查询
            exists = blogLikeRepository.existsByBlogIdAndUserId(blogId, userId);
            if (exists) {
                redisTemplate.opsForSet().add(userLikeKey, String.valueOf(userId));
                redisTemplate.expire(userLikeKey, REDIS_EXPIRE_DAYS, TimeUnit.DAYS);
            }
        }
        return Boolean.TRUE.equals(exists);
    }

    public Long getBlogLikeCount(Long blogId) {
        String key = BLOG_LIKE_KEY + blogId;
        String count = (String) redisTemplate.opsForValue().get(key);
        if (count == null) {
            // 如果Redis中没有数据，从数据库查询
            long dbCount = blogLikeRepository.countByBlogId(blogId);
            redisTemplate.opsForValue().set(key, String.valueOf(dbCount));
            redisTemplate.expire(key, REDIS_EXPIRE_DAYS, TimeUnit.DAYS);
            return dbCount;
        }
        return Long.parseLong(count);
    }

    // 每天凌晨3点同步数据到数据库
    @Scheduled(cron = "0 0 3 * * ?")
    public void syncLikesToDb() {
        // 这里可以添加同步逻辑，但由于我们已经实时同步到数据库了
        // 这个方法主要用于以防万一的数据校验
        loadLikesFromDb();
    }
}
