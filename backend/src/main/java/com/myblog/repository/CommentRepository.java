package com.myblog.repository;

import com.myblog.model.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    Page<Comment> findByPostIdAndParentCommentIsNullOrderByCreateTimeDesc(Long postId, Pageable pageable);
    Page<Comment> findByParentCommentIdOrderByCreateTimeAsc(Long parentId, Pageable pageable);
}