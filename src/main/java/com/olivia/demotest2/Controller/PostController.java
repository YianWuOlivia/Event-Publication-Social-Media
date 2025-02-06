package com.olivia.demotest2.controller;

import com.olivia.demotest2.entity.Post;
import com.olivia.demotest2.dto.PostWithUserDTO;
import com.olivia.demotest2.Service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/posts")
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

    @PostMapping
    public ResponseEntity<Post> createPost(
            @RequestPart(value = "post", required = true) Post post,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws IOException {

        return ResponseEntity.ok(postService.createPost(post, files));
    }

    @GetMapping
    public ResponseEntity<Page<Post>> getPosts(Pageable pageable) {
        return ResponseEntity.ok(postService.getPosts(pageable));
    }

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

    @PutMapping("/{id}")
    public ResponseEntity<Post> updatePost(
            @PathVariable Long id,
            @RequestPart(value = "updatedPost", required = true) Post updatedPost,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws IOException {

        return ResponseEntity.ok(postService.updatePost(id, updatedPost, files));
    }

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
    @GetMapping("/recent")
    public ResponseEntity<List<PostWithUserDTO>> getRecentPosts() {
        List<PostWithUserDTO> recentPosts = postService.getRecentPosts();
        return ResponseEntity.ok(recentPosts);
    }

    // Endpoint for when a user likes a post
    @PostMapping("/{id}/like")
    public ResponseEntity<String> likePost(@PathVariable Long id, @RequestParam Long userId) {
        // Log the "like" interaction
        userBehaviorService.logUserInteraction(userId, id, "like", "Post");

        postService.incrementLikes(id);

        // Perform additional actions (e.g., update like count, etc.)
        return ResponseEntity.ok("Post liked successfully!");
    }

    // Endpoint for when a user views a post
    @PostMapping("/{id}/view")
    public ResponseEntity<String> viewPost(@PathVariable Long id, @RequestParam Long userId) {
        // Log the "view" interaction
        userBehaviorService.logUserInteraction(userId, id, "view", "Post");

        postService.incrementViews(id);

        // Perform additional actions (e.g., update view count, etc.)
        return ResponseEntity.ok("Post viewed successfully!");
    }

    // Endpoint to collect a post
    @PostMapping("/{postId}/collect")
    public ResponseEntity<String> collectPost(@PathVariable Long postId, @RequestParam Long userId) {
        try {
            postService.collectPost(userId, postId);
            return ResponseEntity.ok("Post collected successfully.");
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
}

