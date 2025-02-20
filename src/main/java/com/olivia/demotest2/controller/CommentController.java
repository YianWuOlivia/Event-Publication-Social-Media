package com.olivia.demotest2.controller;

import com.olivia.demotest2.entity.Comment;
import com.olivia.demotest2.Service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
    @Operation(
            summary = "Create a new comment 创建评论·",
            description = "Creates a new comment for a given content type and ID, with optional parent and reply-to references."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Comment created successfully",
                    content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Comment.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Comment> createComment(@Parameter(description = "Content of the comment", required = true)
                                                     @RequestParam String content,

                                                 @Parameter(description = "Type of the content being commented on (post/video/activity)", required = true)
                                                     @RequestParam String contentType,

                                                 @Parameter(description = "ID of the content being commented on", required = true)
                                                     @RequestParam Long contentId,

                                                 @Parameter(description = "User ID of the commenter", required = true)
                                                     @RequestParam Long userId,

                                                 @Parameter(description = "Parent comment ID (创建二级评论的话要填写父级评论的id)", required = false)
                                                     @RequestParam(required = false) Long parentId,

                                                 @Parameter(description = "ID of the comment being directly replied to （三级评论的话要填写它在回复的那条评论的id)", required = false)
                                                     @RequestParam(required = false) Long replyTo) {
        return ResponseEntity.ok(commentService.createComment(content, contentType, contentId, userId, parentId, replyTo));
    }

    /**
     * 获得评论
     * @param contentId
     * @return
     */
    @GetMapping("/getFirstClassComments")
    @Operation(
            summary = "Retrieve all first-class comments (获取所有一级评论）",
            description = "Fetches all first-level comments for a given content type and content ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of comments",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Comment.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid input parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<Comment>> getComments(
            @Parameter(description = "ID of the content whose comments are to be fetched", required = true, example = "3") @RequestParam Long contentId,
            @Parameter(description = "Type of content (post, activity, video)", required = true, example = "post") @RequestParam String contentType) {
        return ResponseEntity.ok(commentService.getComments(contentId, contentType));
    }

    //only need one parameter: the id of the parent comment
    @GetMapping("/getSecondClassComments")
    @Operation(
            summary = "Retrieve second-class comments",
            description = "Fetches all second-level comments (replies) for a given first-level comment ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of replies",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Comment.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid input parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<Comment>> getSecondComments(
            @Parameter(description = "ID of the first-class comment", required = true, example = "2001") @RequestParam Long commentId) {
        return ResponseEntity.ok(commentService.getSecondComments(commentId));
    }

    /**
     * 更新评论
     * @param id
     * @param newContent
     * @return
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a comment", description = "Updates the content of an existing comment by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully updated the comment",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Comment.class))),
            @ApiResponse(responseCode = "404", description = "Comment not found")
    })
    public ResponseEntity<Comment> updateComment(
            @Parameter(description = "ID of the comment to update", required = true, example = "1") @PathVariable Long id,
            @Parameter(description = "New content for the comment", required = true, example = "新的评论内容") @RequestParam String newContent) {
        return ResponseEntity.ok(commentService.updateComment(id, newContent));
    }

    /**
     * 删除评论
     * @param id
     * @param userId
     * @return
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a comment", description = "Deletes a comment by its ID if the user is authorized.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comment deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Comment not found or unauthorized request")
    })
    public ResponseEntity<String> deleteComment(
            @Parameter(description = "ID of the comment to delete", required = true, example = "1") @PathVariable Long id,
            @Parameter(description = "User ID attempting to delete the comment", required = true, example = "2") @RequestParam Long userId) {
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
    @Operation(summary = "Like a comment", description = "Increments the like count of a comment by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comment liked successfully"),
            @ApiResponse(responseCode = "404", description = "Comment not found")
    })
    public ResponseEntity<String> likeComment(@Parameter(description = "ID of the comment to like", required = true, example = "1") @PathVariable Long id) {
        String message = commentService.likeComment(id);
        if (message.equals("Comment not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message); // Not found for missing comment
        }
        return ResponseEntity.ok(message); // Success message
    }


}
