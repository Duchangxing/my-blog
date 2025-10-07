package com.myblog.repository;

import com.myblog.model.BlogLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogLikeRepository extends JpaRepository<BlogLike, Long> {
    
    boolean existsByBlogIdAndUserId(Long blogId, Long userId);
    
    void deleteByBlogIdAndUserId(Long blogId, Long userId);
    
    @Query("SELECT bl.blogId, COUNT(bl) FROM BlogLike bl GROUP BY bl.blogId")
    List<Object[]> countLikesGroupByBlogId();
    
    long countByBlogId(Long blogId);
}
