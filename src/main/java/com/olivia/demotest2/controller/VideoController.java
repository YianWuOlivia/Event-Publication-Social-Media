package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.UserBehaviorService;
import com.olivia.demotest2.Service.VideoService;
import com.olivia.demotest2.utils.JwtTokenProvider;
import com.olivia.demotest2.entity.Video;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/videos")
public class VideoController {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private VideoService videoService;  // Autowire the VideoRecommendationService

    @Autowired
    private UserBehaviorService userBehaviorLogService;  // Autowire the UserBehaviorLogService

    // Endpoint to save user behavior (view or like)
    /**
     * 保存用户行为
     * @param userId
     * @param contentId
     * @param contentType
     * @param interactionType
     */
    @PostMapping("/saveBehavior")
    public void saveUserBehavior(@RequestParam Long userId,
                                 @RequestParam Long contentId,
                                 @RequestParam String contentType,
                                 @RequestParam String interactionType) {
        userBehaviorLogService.logUserInteraction(userId, contentId, interactionType, contentType);
    }

    // Endpoint to get video recommendations

    /**
     * 获得视频推荐
     * @param request
     * @return
     */
    @GetMapping("/recommend")
    public List<Video> getVideoRecommendations(HttpServletRequest request) {
        // Extract user ID from the JWT token
        String token = request.getHeader("token");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        return videoService.recommendVideos(userId);
    }

    // Endpoint for when a user likes a post

    /**
     * 点赞视频
     * @param id
     * @param request
     * @return
     */
    @PostMapping("/{id}/like")
    public ResponseEntity<String> likeVideo(@PathVariable Long id, HttpServletRequest request) {
        // Extract user ID from the JWT token
        String token = request.getHeader("token");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        // Log the "like" interaction
        userBehaviorLogService.logUserInteraction(userId, id, "like", "Video");

        videoService.incrementLikes(id);

        // Perform additional actions (e.g., update like count, etc.)
        return ResponseEntity.ok("Video liked successfully!");
    }

    // Endpoint for when a user views a post

    /**
     * 观看视频
     * @param id
     * @param request
     * @return
     */
    @PostMapping("/{id}/view")
    public ResponseEntity<String> viewVideo(@PathVariable Long id, HttpServletRequest request) {
        // Extract user ID from the JWT token
        String token = request.getHeader("token");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        // Log the "view" interaction
        userBehaviorLogService.logUserInteraction(userId, id, "view", "Video");

        videoService.incrementViews(id);

        // Perform additional actions (e.g., update view count, etc.)
        return ResponseEntity.ok("Video viewed successfully!");
    }


    /**
     * 收藏视频
     * @param videoId
     * @param userId
     * @return
     */
    ///重复收藏的后端代码处理没有，前端的收藏按钮应该是只有一个按钮要么点一次收藏再点一次取消收藏，应该不会出现重复收藏的可能
    @PostMapping("/{videoId}/collect")
    public ResponseEntity<String> collectVideo(@PathVariable Long videoId, @RequestParam Long userId) {
        try {
            String result=videoService.collectVideo(userId, videoId);
            return ResponseEntity.ok( result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * 取消收藏视频
     * @param videoId
     * @param userId
     * @return
     */
    @PostMapping("/{videoId}/undocollect")
    public ResponseEntity<String> undoCollectPost(@PathVariable Long videoId, @RequestParam Long userId) {
        try {
            String result=videoService.undoCollectVideo(userId, videoId);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

}
