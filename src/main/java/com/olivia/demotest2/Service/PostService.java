package com.olivia.demotest2.Service;

import com.olivia.demotest2.Exception.BaseException;
import com.olivia.demotest2.common.BaseContext;
import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.Post;
import com.olivia.demotest2.dto.PostWithUserDTO;
import com.olivia.demotest2.entity.User;
import com.olivia.demotest2.repository.CommentRepository;
import com.olivia.demotest2.repository.PostRepository;
import com.olivia.demotest2.repository.UserBehaviorLogRepository;
import com.olivia.demotest2.repository.UserRepository;
import com.olivia.demotest2.response.InteractMessage;
import com.olivia.demotest2.utils.AliOSSUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.olivia.demotest2.ws.WebSocketServer.sendInteractMessage;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private AliOSSUtils aliOSSUtils;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserBehaviorLogRepository userBehaviorLogRepository;

    @Autowired
    private UserBehaviorService userBehaviorService;
//    public Post createPost(Post post, MultipartFile file) throws IOException {
//        post.setCreatedAt(LocalDateTime.now());
//        post.setUpdatedAt(LocalDateTime.now());
//        if (file != null) {
//            String url = aliOSSUtils.upload(file);
//            post.setImages(url);
//        }
//        return postRepository.save(post);
//    }
public Post createPost(Post post, List<MultipartFile> files) throws IOException {
    post.setCreatedAt(LocalDateTime.now());
    post.setUpdatedAt(LocalDateTime.now());

    if (files != null && !files.isEmpty()) {
        List<String> imageUrls = new ArrayList<>();
        for (int i = 0; i < Math.min(files.size(), 9); i++) {
            String url = aliOSSUtils.upload(files.get(i));
            imageUrls.add(url);
        }
        post.setImages(imageUrls);  // Set the list of image URLs
    }
    Long currentId = BaseContext.getCurrentId();
    Optional<User> user = userRepository.findById(currentId);
    if (!user.isPresent()) {
        throw new BaseException("User not found");
    }
    post.setUserId(user.get().getId());
    post.setNickname(user.get().getNickname());

    return postRepository.save(post);
}

    public Page<Post> getPosts(Pageable pageable) {
        return postRepository.findAll(pageable);
    }

    public Post getPostById(Long id) {
        return postRepository.findById(id).orElseThrow(() -> new RuntimeException("Post not found"));
    }

//    public Post updatePost(Long id, Post updatedPost, MultipartFile file) throws IOException {
//        Post post = getPostById(id);
//        post.setTitle(updatedPost.getTitle());
//        post.setContent(updatedPost.getContent());
//        post.setTags(updatedPost.getTags());
//        if (file != null) {
//            String url = aliOSSUtils.upload(file);
//            post.setImages(url);
//        }
//        post.setAddress(updatedPost.getAddress());
//        post.setEventDate(updatedPost.getEventDate());
//        post.setUpdatedAt(LocalDateTime.now());
//        return postRepository.save(post);
//    }

    public Post updatePost(Long id, Post updatedPost, List<MultipartFile> files) throws IOException {
        Post post = postRepository.findById(id).orElseThrow(() -> new RuntimeException("Post not found"));

        post.setTitle(updatedPost.getTitle());
        post.setContent(updatedPost.getContent());
        post.setTags(updatedPost.getTags());
        post.setAddress(updatedPost.getAddress());
        post.setEventDate(updatedPost.getEventDate());
        post.setUpdatedAt(LocalDateTime.now());
        post.setActivityId(updatedPost.getActivityId());

        if (files != null && !files.isEmpty()) {
            List<String> imageUrls = new ArrayList<>();
            for (int i = 0; i < Math.min(files.size(), 9); i++) {
                String url = aliOSSUtils.upload(files.get(i));
                imageUrls.add(url);
            }
            post.setImages(imageUrls);  // Update the image list
        }

        return postRepository.save(post);
    }

    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }

    public void incrementViews(Long postId) {
        Post post = getPostById(postId);
        post.setViews(post.getViews() + 1);
        postRepository.save(post);
    }

    public void incrementLikes(Long postId) {
        Post post = getPostById(postId);
        post.setLikes(post.getLikes() + 1);
        postRepository.save(post);

        //推送互动消息给帖子作者
        InteractMessage interactMessage = new InteractMessage();
        User user = userRepository.findById(BaseContext.getCurrentId()).get();
        interactMessage.setName(user.getNickname());
        interactMessage.setImageUrl(user.getAvatarUrl());
        interactMessage.setContent("点赞了你发布的"+post.getTitle()+"帖子");
        sendInteractMessage(post.getUserId(),interactMessage);
    }

    @Transactional
    public void deletePostWithComments(Long postId) {
        // Delete comments first
        commentRepository.deleteByContentIdAndContentType(postId, "post");

        // Delete post
        postRepository.deleteById(postId);
    }

    // Method to get the top 100 most recently created posts
    public List<PostWithUserDTO> getRecentPosts() {
        Pageable pageable = PageRequest.of(0, 100); // Get the first 100 posts
        List<Post> posts = postRepository.findTop100MostRecentPosts(pageable);
//        List<PostWithUserDTO> postsWithUsers = new ArrayList<>();
//        for (Post post : posts) {
//            Long userId = post.getUserId();
//            User user = userRepository.findById(userId).get();
//            postsWithUsers.add(new PostWithUserDTO(post, user));
//        }
//        return postsWithUsers;
        // Step 2: Collect all unique userIds from posts
        Set<Long> userIds = posts.stream()
                .map(Post::getUserId)
                .collect(Collectors.toSet());

        // Step 3: Fetch all users in one batch query
        List<User> users = userRepository.findAllById(userIds);

        // Step 4: Create a Map of userId to User for fast lookup
        Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        // Step 5: Map posts to PostWithUserDTOs
        List<PostWithUserDTO> postsWithUsers = posts.stream()
                .map(post -> {
                    User user = userMap.get(post.getUserId());
                    return new PostWithUserDTO(post, user);
                })
                .collect(Collectors.toList());

        // Step 6: Return the list
        return postsWithUsers;
    }

    // Method to collect a post
    public void collectPost(Long userId, Long postId) {

        // Find the post by its ID
        Optional<Post> optionalPost = postRepository.findById(postId);

        // Check if the post exists
        if (optionalPost.isPresent()) {
            userBehaviorService.logUserInteraction(userId, postId, "collect", "Post");
            Post post = optionalPost.get();

            // Increment the collects field
            post.setCollects(post.getCollects() + 1);

            // Save the updated post back to the database
            postRepository.save(post);

            //推送互动消息给帖子作者
            InteractMessage interactMessage = new InteractMessage();
            User user = userRepository.findById(BaseContext.getCurrentId()).get();
            interactMessage.setName(user.getNickname());
            interactMessage.setImageUrl(user.getAvatarUrl());
            interactMessage.setContent("收藏了你发布的"+post.getTitle()+"帖子");
            sendInteractMessage(post.getUserId(),interactMessage);
        } else {
            throw new IllegalArgumentException("Post not found with id: " + postId);
        }
    }

    //取消收藏帖子
    public String undoCollectPost(Long userId, Long postId) {
        // Find the activity by its ID
        Optional<Post> optionalPost = postRepository.findById(postId);

        // Check if the activity exists
        if (optionalPost.isPresent()) {
            Post post = optionalPost.get();
            // Attempt to delete the original collect log entry
            boolean deleted = userBehaviorService.deleteUserInteraction(userId, postId, "collect", "Post");

            if (!deleted) {
                return "您尚未收藏此视频，无法取消收藏！";
            }

            // Check if the collects field is greater than 0 to avoid negative values
            if (post.getCollects() > 0) {
                // Decrement the collects field
                post.setCollects(post.getCollects() - 1);
                // Save the updated activity back to the database
                postRepository.save(post);

                //推送互动消息给帖子作者
                InteractMessage interactMessage = new InteractMessage();
                User user = userRepository.findById(BaseContext.getCurrentId()).get();
                interactMessage.setName(user.getNickname());
                interactMessage.setImageUrl(user.getAvatarUrl());
                interactMessage.setContent("取消收藏了你发布的"+post.getTitle()+"帖子");
                sendInteractMessage(post.getUserId(),interactMessage);

                return "帖子取消收藏成功！";
            } else {
                return "此帖子当前没有收藏！";
            }
        } else {
            return "此帖子不存在！";
        }
    }
    // Method to get all posts collected by a user
    public List<Post> getAllCollectedPosts(Long userId) {
        // Fetch the list of post IDs
        List<Long> collectedPostIds = userBehaviorLogRepository.findByUserIdAndInteractionTypeAndContentType(userId, "collect", "Post");

        // Convert the list of IDs to a list of Post entities
        return collectedPostIds.stream()
                .map(postId -> postRepository.findById(postId)
                        .orElseThrow(() -> new RuntimeException("Post not found for ID: " + postId)))
                .collect(Collectors.toList());
    }

    //分页查询当前用户发布的帖子
    public Page<Post> getPostsByUserId(Long userId,Pageable pageable) {
        return postRepository.findByUserId(userId, pageable);
    }

    public List<Post> getAllCollectedPost(Long currentId, Pageable pageable) {
        return userBehaviorLogRepository.findByUserIdAndInteractionTypeAndContentType(currentId, "collect", "Post", pageable)
                .stream()
                .map(log -> postRepository.findById(log.getContentId()).orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}


