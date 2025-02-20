package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.Comment;
import io.lettuce.core.dynamic.annotation.Param;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    void deleteByContentId(Long postId);
    @Query("SELECT c FROM Comment c WHERE c.contentId = :contentId AND c.contentType = :contentType AND c.parentId = 0")
    List<Comment> findByContentIdAndContentType(@Param("contentId") Long contentId, @Param("contentType") String contentType);
    List<Comment> findByParentId(Long parentId);
    void deleteByContentIdAndContentType(Long contentId, String contentType);
    @Transactional
    void deleteByParentIdOrReplyTo(Long parentId, Long replyTo);

    List<Comment> findByUserId(Long userId);
    List<Comment> findByReplyTo(Long replyTo);
}
