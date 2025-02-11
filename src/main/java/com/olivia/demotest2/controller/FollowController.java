package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.FollowService;
import com.olivia.demotest2.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/follow")
public class FollowController {

    @Autowired
    private FollowService followService;

    // Follow a user

    /**
     * 关注用户
     * @param followerId
     * @param followedUserId
     */
    @PostMapping("/follow")
    public void followUser(@RequestParam Long followerId, @RequestParam Long followedUserId) {
        followService.followUser(followerId, followedUserId);
    }

    // Unfollow a user

    /**
     * 取消关注
     * @param followerId
     * @param followedUserId
     */
    @PostMapping("/unfollow")
    public void unfollowUser(@RequestParam Long followerId, @RequestParam Long followedUserId) {
        followService.unfollowUser(followerId, followedUserId);
    }

    // Check if a user is following another user
    /**
     * 查看用户是否关注了另一个用户
     * @param followerId
     * @param followedUserId
     * @return
     */
    @GetMapping("/isFollowing")
    public boolean isFollowing(@RequestParam Long followerId, @RequestParam Long followedUserId) {
        return followService.isFollowing(followerId, followedUserId);
    }

    /**
     * 获得好友（互关）
     * @param userId
     * @return
     */
    @GetMapping("/friends")
    public ResponseEntity<List<User>> getFriends(@RequestParam("userId") Long userId) {
        List<User> friends = followService.getFriendsByUserId(userId);
        if (friends.isEmpty()) {
            return ResponseEntity.noContent().build(); // If no friends found
        }
        return ResponseEntity.ok(friends);
    }
}
