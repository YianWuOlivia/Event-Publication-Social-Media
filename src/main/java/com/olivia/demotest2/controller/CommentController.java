package com.olivia.demotest2.controller;

import com.olivia.demotest2.entity.Comment;
import com.olivia.demotest2.Service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comments")
public class CommentController {
    @Autowired
    private CommentService commentService;

    @PostMapping
    public ResponseEntity<Comment> createComment(@RequestBody Comment comment) {
        return ResponseEntity.ok(commentService.createComment(comment));
    }

    /**
     * 获得评论
     * @param contentId
     * @param parentId
     * @param page
     * @param size
     * @return
     */
    @GetMapping
    public ResponseEntity<List<Comment>> getComments(
            @RequestParam Long contentId,
            @RequestParam(required = false, defaultValue = "0") Long parentId,
            @RequestParam int page,
            @RequestParam int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(commentService.getComments(contentId, parentId, pageable));
    }

    /**
     * 更新评论
     * @param id
     * @param newContent
     * @return
     */
    @PutMapping("/{id}")
    public ResponseEntity<Comment> updateComment(@PathVariable Long id, @RequestParam String newContent) {
        return ResponseEntity.ok(commentService.updateComment(id, newContent));
    }

    /**
     * 删除评论
     * @param id
     * @param userId
     * @return
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteComment(@PathVariable Long id, @RequestParam Long userId) {
        String message = commentService.deleteComment(id, userId);
        if (message.equals("Comment not found") || message.equals("You can only delete your own comment")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message); // Bad request for errors
        }
        return ResponseEntity.ok(message); // Success message
    }

    /**
     * 点赞评论
     * @param id
     * @return
     */
    @PostMapping("/{id}/like")
    public ResponseEntity<String> likeComment(@PathVariable Long id) {
        String message = commentService.likeComment(id);
        if (message.equals("Comment not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message); // Not found for missing comment
        }
        return ResponseEntity.ok(message); // Success message
    }


}
