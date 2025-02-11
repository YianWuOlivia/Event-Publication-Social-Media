package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.Comment;
import com.olivia.demotest2.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserBehaviorService userBehaviorService;

    //Delete a comment by its ID
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }

    //Creating a new comment
    public Comment createComment(Comment comment) {
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());
        Long postId = comment.getContentId();
        Long userId = comment.getUserId();
        String contentType = comment.getContentType();
        userBehaviorService.logUserInteraction(userId, postId, "comment", contentType);
        return commentRepository.save(comment);
    }

    public List<Comment> getComments(Long contentId, Long parentId, Pageable pageable) {
        return commentRepository.findByContentIdAndParentId(contentId, parentId, pageable);
    }

    public Comment updateComment(Long id, String newContent) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        comment.setContent(newContent);
        comment.setUpdatedAt(LocalDateTime.now());
        return commentRepository.save(comment);
    }

    public String deleteComment(Long id, Long userId) {
        Comment comment = commentRepository.findById(id).orElse(null);
        if (comment == null) {
            return "Comment not found"; // Comment doesn't exist
        }

        if (!comment.getUserId().equals(userId)) {
            return "You can only delete your own comment"; // Unauthorized attempt to delete someone else's comment
        }

        comment.setStatus(2); // Set status to 'deleted'
        commentRepository.save(comment);
        return "Comment deleted successfully"; // Success message
    }

    public String likeComment(Long id) {
        Comment comment = commentRepository.findById(id).orElse(null);
        if (comment == null) {
            return "Comment not found"; // Comment doesn't exist
        }

        comment.setLikeCount(comment.getLikeCount() + 1);
        commentRepository.save(comment);
        return "Comment liked successfully"; // Success message
    }

    // Method to delete all comments for a specific postId
    public void deleteCommentsByPostId(Long postId) {
        commentRepository.deleteByContentId(postId);
    }
}
