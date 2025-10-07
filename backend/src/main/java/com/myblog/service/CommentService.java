package com.myblog.service;

import com.myblog.exception.ResourceNotFoundException;
import com.myblog.model.Comment;
import com.myblog.model.User;
import com.myblog.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;

    @Transactional
    public Comment createComment(Comment comment) {
        return commentRepository.save(comment);
    }

    public Page<Comment> getPostComments(Long postId, Pageable pageable) {
        return commentRepository.findByPostIdAndParentCommentIsNullOrderByCreateTimeDesc(postId, pageable);
    }

    public Page<Comment> getCommentReplies(Long parentId, Pageable pageable) {
        return commentRepository.findByParentCommentIdOrderByCreateTimeAsc(parentId, pageable);
    }

    @Transactional
    public void deleteComment(Long id, User currentUser) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("评论不存在"));

        if (!comment.getAuthor().getId().equals(currentUser.getId())) {
            throw new IllegalStateException("没有权限删除此评论");
        }

        commentRepository.delete(comment);
    }
}