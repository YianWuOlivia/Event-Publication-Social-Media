package com.olivia.demotest2.Service;

import com.olivia.demotest2.Exception.UnauthorizedAccessException;
import com.olivia.demotest2.entity.Comment;
import com.olivia.demotest2.entity.User;
import com.olivia.demotest2.repository.CommentRepository;
import com.olivia.demotest2.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CommentService {
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Autowired
    private UserRepository userRepository;

    //Delete a comment by its ID
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }

    //Creating a new comment
    public Comment createComment(String content, String contentType, Long contentId, Long userId, Long parentId, Long replyTo) {
        Comment comment = new Comment();
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            User user1 = user.get();
            comment.setUserName(user1.getNickname());
            comment.setAvatar(user1.getAvatarUrl());
            comment.setUserId(userId);
        } else{
            throw new UnauthorizedAccessException("Invalid user trying to create a comment");
        }
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());
        comment.setContent(content);
        comment.setContentType(contentType);
        comment.setContentId(contentId);
        if (parentId != null){
            comment.setParentId(parentId);
        } else {
            comment.setParentId(0L);
        }
        if (replyTo != null) {
            Optional<Comment> replyComment = commentRepository.findById(replyTo);
            if (replyComment.isPresent()) {
                Comment reply = replyComment.get();
                comment.setReplyToName(reply.getUserName());
                comment.setReplyTo(replyTo);
                comment.setParentId(reply.getParentId());
            } else {
                throw new UnauthorizedAccessException("Invalid reply to trying to create a comment");
            }
        }
        userBehaviorService.logUserInteraction(userId, contentId, "comment", contentType);
        return commentRepository.save(comment);
    }

    public List<Comment> getComments(Long contentId, String contentType) {
        return commentRepository.findByContentIdAndContentType(contentId, contentType);
    }

    public List<Comment> getSecondComments(Long commentId) {
        return commentRepository.findByParentId(commentId);
    }

    public Comment updateComment(Long id, String newContent) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        comment.setContent(newContent);
        comment.setUpdatedAt(LocalDateTime.now());
        return commentRepository.save(comment);
    }

    @Transactional
    public String deleteComment(Long id, Long userId) {
        Comment comment = commentRepository.findById(id).orElse(null);
        if (comment == null) {
            return "Comment not found"; // Comment doesn't exist
        }

        if (!comment.getUserId().equals(userId)) {
            return "You can only delete your own comment"; // Unauthorized attempt to delete someone else's comment
        }

        // Delete all related comments (child comments)
        commentRepository.deleteByParentIdOrReplyTo(id, id);

        // Delete the comment itself
        commentRepository.delete(comment);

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
