package com.olivia.demotest2.controller;

import com.olivia.demotest2.common.BaseContext;
import com.olivia.demotest2.entity.Post;
import com.olivia.demotest2.dto.PostWithUserDTO;
import com.olivia.demotest2.Service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/posts")
@Tag(name = "PostController", description = "帖子相关接口")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserBehaviorService userBehaviorService;

//    @PostMapping
//    public ResponseEntity<Post> createPost(@RequestPart(value = "post", required = true) Post post,
//                                           @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
//
//        // Create a new Post object
////        Post post = new Post();
////        post.setTitle(title); // Required
////        post.setUserId(userId); // Required
////        post.setContent(content);
////        post.setTags(tags);
////        post.setAddress(address);
////        post.setEventDate(eventDate != null ? LocalDateTime.parse(eventDate) : null);
//        return ResponseEntity.ok(postService.createPost(post, file));
//    }

    /**
     * 创建帖子
     * @param post
     * @param files
     * @return
     * @throws IOException
     */
    @PostMapping
    public ResponseEntity<Post> createPost(
            @RequestPart(value = "post", required = true) Post post,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws IOException {

        return ResponseEntity.ok(postService.createPost(post, files));
    }

    /**
     * 获取帖子
     * @param pageable
     * @return
     */
    @GetMapping
    public ResponseEntity<Page<Post>> getPosts(Pageable pageable) {
        return ResponseEntity.ok(postService.getPosts(pageable));
    }

    /**
     * 获取帖子
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public ResponseEntity<Post> getPostById(@PathVariable Long id) {
        postService.incrementViews(id); // 增加浏览次数
        return ResponseEntity.ok(postService.getPostById(id));
    }

//    @PutMapping("/{id}")
//    public ResponseEntity<Post> updatePost(@PathVariable Long id,
//                                           @RequestPart(value = "updatedPost", required = true) Post updatedPost,
//                                           @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
//        return ResponseEntity.ok(postService.updatePost(id, updatedPost, file));
//    }

    /**
     * 更新帖子
     * @param id
     * @param updatedPost
     * @param files
     * @return
     * @throws IOException
     */
    @PutMapping("/{id}")
    public ResponseEntity<Post> updatePost(
            @PathVariable Long id,
            @RequestPart(value = "updatedPost", required = true) Post updatedPost,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws IOException {

        return ResponseEntity.ok(postService.updatePost(id, updatedPost, files));
    }

    /**
     * 删除帖子
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        try {
            postService.deletePostWithComments(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            // Return a bad request with an error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    // Get the top 100 most recently created posts
    /**
     * 获得最新的帖子
     * @return
     */
    @GetMapping("/recent")
    public ResponseEntity<List<PostWithUserDTO>> getRecentPosts() {
        List<PostWithUserDTO> recentPosts = postService.getRecentPosts();
        return ResponseEntity.ok(recentPosts);
    }

    // Endpoint for when a user likes a post

    /**
     * 点赞帖子
     * @param id
     * @param userId
     * @return
     */
    @PostMapping("/{id}/like")
    public ResponseEntity<String> likePost(@PathVariable Long id, @RequestParam Long userId) {
        // Log the "like" interaction
        userBehaviorService.logUserInteraction(userId, id, "like", "Post");

        postService.incrementLikes(id);

        // Perform additional actions (e.g., update like count, etc.)
        return ResponseEntity.ok("Post liked successfully!");
    }

    // Endpoint for when a user views a post

    /**
     * 观看帖子
     * @param id
     * @param userId
     * @return
     */
    @PostMapping("/{id}/view")
    public ResponseEntity<String> viewPost(@PathVariable Long id, @RequestParam Long userId) {
        // Log the "view" interaction
        userBehaviorService.logUserInteraction(userId, id, "view", "Post");

        postService.incrementViews(id);

        // Perform additional actions (e.g., update view count, etc.)
        return ResponseEntity.ok("Post viewed successfully!");
    }

    // Endpoint to collect a post

    /**
     * 收藏一篇帖子
     * @param postId
     * @param userId
     * @return
     */
    ///重复收藏的后端代码处理没有，前端的收藏按钮应该是只有一个按钮要么点一次收藏再点一次取消收藏，应该不会出现重复收藏的可能
    @PostMapping("/{postId}/collect")
    public ResponseEntity<String> collectPost(@PathVariable Long postId, @RequestParam Long userId) {
        try {
            postService.collectPost(userId, postId);
            return ResponseEntity.ok("Post collected successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * 取消收藏一篇帖子
     * @param postId
     * @param userId
     * @return
     */
    @PostMapping("/{postId}/undocollect")
    public ResponseEntity<String> undoCollectPost(@PathVariable Long postId, @RequestParam Long userId) {
        try {
            postService.undoCollectPost(userId, postId);
            return ResponseEntity.ok("Post undo collected successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Endpoint to get all posts collected by a user
    @GetMapping("/collection")
    public ResponseEntity<List<Post>> getAllCollectedPosts(@RequestParam Long userId) {
        List<Post> collectedPosts = postService.getAllCollectedPosts(userId);
        if (collectedPosts.isEmpty()) {
            return ResponseEntity.noContent().build(); // If no posts are collected
        }
        return ResponseEntity.ok(collectedPosts);
    }

    /**
     * 根据用户id获取当前用户发布的帖子
     * @param page
     * @param size
     * @return
     */
    @Operation(summary = "根据用户id获取当前用户发布的帖子")
    @GetMapping("/user/{userId}/posts")
    @ApiResponse(
            responseCode = "200",
            description = "获取成功",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Page.class)
            )
    )
    public ResponseEntity<Page<Post>> getPostsByUserId(@RequestParam(required = true) @Parameter(description = "页码") Integer page,
                                                       @Parameter(description = "每页数量") @RequestParam(required = true) int size) {
        Pageable pageable = PageRequest.of(page, size);
        Long currentId = BaseContext.getCurrentId();
        Page<Post> posts = postService.getPostsByUserId(currentId,pageable);
        return ResponseEntity.ok(posts);
    }

    /**
     * 获取当前用户收藏的帖子
     * @param page
     * @param size
     * @return
     */
    @Operation(summary = "获取当前用户收藏的帖子")
    @GetMapping("/user/{userId}/collections")
    @ApiResponse(
            responseCode = "200",
            description = "获取成功",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Page.class)
            )
    )
    public ResponseEntity<Page<Post>> getCollectionsByUserId(@RequestParam(required = true) @Parameter(description = "页码") Integer page,
                                                       @Parameter(description = "每页数量") @RequestParam(required = true) int size) {
        Long currentId = BaseContext.getCurrentId();
        Pageable pageable = PageRequest.of(page, size);
        List<Post> posts = postService.getAllCollectedPost(currentId,pageable);
        return ResponseEntity.ok(new PageImpl<>(posts, pageable, posts.size()));
    }
}

