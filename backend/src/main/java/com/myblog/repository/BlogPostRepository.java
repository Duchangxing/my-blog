package com.myblog.repository;

import com.myblog.model.BlogPost;
import com.myblog.model.User;
import com.myblog.model.Visibility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {
    @Query("SELECT b FROM BlogPost b WHERE b.visibility = 'PUBLIC' OR " +
           "(:user IS NOT NULL AND b.visibility = 'PRIVATE' AND b.author = :user) OR " +
           "(:user IS NOT NULL AND b.visibility = 'FRIENDS' AND b.author IN :friendsList)")
    Page<BlogPost> findAccessiblePosts(@Param("user") User user, 
                                     @Param("friendsList") java.util.List<User> friendsList,
                                     Pageable pageable);

    Page<BlogPost> findByAuthor(User author, Pageable pageable);

    @Query("SELECT b FROM BlogPost b WHERE b.visibility = 'PUBLIC' AND " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.content) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<BlogPost> searchPublicPosts(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT COUNT(b) FROM BlogPost b WHERE b.author = :user")
    long countByAuthor(@Param("user") User user);

    @Query("SELECT b FROM BlogPost b WHERE b.author = :user AND b.visibility = :visibility")
    Page<BlogPost> findByAuthorAndVisibility(@Param("user") User user, 
                                           @Param("visibility") Visibility visibility, 
                                           Pageable pageable);
}