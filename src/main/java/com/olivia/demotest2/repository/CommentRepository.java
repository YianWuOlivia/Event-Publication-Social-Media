package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.Comment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    void deleteByContentId(Long postId);
    List<Comment> findByContentIdAndParentId(Long contentId, Long parentId, Pageable pageable);
    List<Comment> findByParentId(Long parentId);
    void deleteByContentIdAndContentType(Long contentId, String contentType);
}
