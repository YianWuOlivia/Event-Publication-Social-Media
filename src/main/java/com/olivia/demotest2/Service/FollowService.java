package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.Follow;
import com.olivia.demotest2.entity.User;
import com.olivia.demotest2.repository.FollowRepository;
import com.olivia.demotest2.repository.UserRepository;
import com.olivia.demotest2.response.InteractMessage;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

import static com.olivia.demotest2.ws.WebSocketServer.sendInteractMessage;

@Service
public class FollowService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FollowRepository followRepository;

    @Transactional
    public Optional<Follow> findfollow(Long followerId, Long followedUserId) {
        User follower = userRepository.findById(followerId).orElseThrow(() -> new RuntimeException("User not found"));
        User followedUser = userRepository.findById(followedUserId).orElseThrow(() -> new RuntimeException("User not found"));
        return followRepository.findByFollowerAndFollowedUser(follower,followedUser);
    }

    // Follow a user
    @Transactional
    public void followUser(Long followerId, Long followedUserId) {
        User follower = userRepository.findById(followerId).orElseThrow(() -> new RuntimeException("User not found"));
        User followedUser = userRepository.findById(followedUserId).orElseThrow(() -> new RuntimeException("User not found"));

        // Check if the user is already following the other user
        if (followRepository.findByFollowerAndFollowedUser(follower, followedUser).isPresent()) {
            throw new RuntimeException("User is already following the other user");
        }

        // Create follow relationship (if not already following)
        Follow follow = new Follow();
        follow.setFollower(follower);
        follow.setFollowedUser(followedUser);

        followRepository.save(follow);

        followedUser.setFollowersCount(followedUser.getFollowersCount() + 1);
        userRepository.save(follower);

        //推送消息给被关注的人
        InteractMessage interactMessage = new InteractMessage();
        interactMessage.setName(follower.getNickname());
        interactMessage.setImageUrl(follower.getAvatarUrl());
        interactMessage.setContent("关注了你");
        sendInteractMessage(followedUserId,interactMessage);
    }

    // Unfollow a user
    @Transactional
    public void unfollowUser(Long followerId, Long followedUserId) {
        User follower = userRepository.findById(followerId).orElseThrow(() -> new RuntimeException("User not found"));
        User followedUser = userRepository.findById(followedUserId).orElseThrow(() -> new RuntimeException("User not found"));

        // Find and delete the follow relationship
        Follow follow = followRepository.findByFollowerAndFollowedUser(follower, followedUser)
                .orElseThrow(() -> new RuntimeException("Follow relationship not found"));

        followRepository.delete(follow);

        followedUser.setFollowersCount(followedUser.getFollowersCount() - 1);
        userRepository.save(followedUser);
    }

    // Check if a user is following another user
    public boolean isFollowing(Long followerId, Long followedUserId) {
        User follower = userRepository.findById(followerId).orElseThrow(() -> new RuntimeException("User not found"));
        User followedUser = userRepository.findById(followedUserId).orElseThrow(() -> new RuntimeException("User not found"));

        return followRepository.findByFollowerAndFollowedUser(follower, followedUser).isPresent();
    }

    public List<User> getFriendsByUserId(Long userId) {
        return followRepository.findAllFriendsByUserId(userId);
    }

    public Boolean areMutualFriends(Long userId, Long targetId) {
        return followRepository.areMutualFriends(userId, targetId) ;
    }
}
