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
    @PostMapping("/follow")
    public void followUser(@RequestParam Long followerId, @RequestParam Long followedUserId) {
        followService.followUser(followerId, followedUserId);
    }

    // Unfollow a user
    @PostMapping("/unfollow")
    public void unfollowUser(@RequestParam Long followerId, @RequestParam Long followedUserId) {
        followService.unfollowUser(followerId, followedUserId);
    }

    // Check if a user is following another user
    @GetMapping("/isFollowing")
    public boolean isFollowing(@RequestParam Long followerId, @RequestParam Long followedUserId) {
        return followService.isFollowing(followerId, followedUserId);
    }

    @GetMapping("/friends")
    public ResponseEntity<List<User>> getFriends(@RequestParam("userId") Long userId) {
        List<User> friends = followService.getFriendsByUserId(userId);
        if (friends.isEmpty()) {
            return ResponseEntity.noContent().build(); // If no friends found
        }
        return ResponseEntity.ok(friends);
    }
}
