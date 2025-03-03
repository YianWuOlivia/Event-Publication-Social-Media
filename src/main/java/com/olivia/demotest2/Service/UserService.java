package com.olivia.demotest2.Service;

import com.olivia.demotest2.dto.OtherUserInfoDTO;
import com.olivia.demotest2.entity.*;
import com.olivia.demotest2.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private UserBehaviorLogRepository userBehaviorLogRepository;

    @Autowired
    @Lazy
    private UserService userService;

    @Autowired
    private FollowService followService;

    @Autowired
    private StringRedisTemplate redisTemplate;  //Redis配置
    private static final String USER_ID_KEY = "user:id"; //Redis 中的自增键名

    public User register(String phoneNumber, String password) {
        if (userRepository.findByPhoneNumber(phoneNumber).isPresent()) {
            throw new RuntimeException("Phone number already registered.");
        }
        User user = new User();
        user.setPhoneNumber(phoneNumber);
        user.setPassword(password);  // 实际应用中需加密处理

        //生成唯一的用户ID编号
        String userID = generateUserId();
        user.setUserID(userID);
        return userRepository.save(user);
    }

    public String generateUserId() {
        Long userId = redisTemplate.opsForValue().increment(USER_ID_KEY, 1);
        return String.format("%10d", userId);  //生成唯一的用户ID编号，固定长度9位
    }

    public Optional<User> login(String phoneNumber, String password) {
        return userRepository.findByPhoneNumber(phoneNumber)
                .filter(user -> user.getPassword().equals(password));  // Actual implementation should decrypt password
    }

    public Optional<User> getUserProfile(Long userId) {
        return userRepository.findById(userId);
    }

    public User updateUserProfile(Long userId, String nickname, String avatarUrl, String gender, LocalDateTime birthday, String location, String school, String introduction, String backgroundImage) {
        // Get the user using the updated method that returns Optional
        Optional<User> optionalUser = getUserProfile(userId);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();

            // Update fields only if they are provided
            if (nickname != null) {
                user.setNickname(nickname);
            }
            if (avatarUrl != null) {
                user.setAvatarUrl(avatarUrl);
            }
            if (gender != null) {
                user.setGender(gender);
            }
            if (birthday != null) {
                user.setBirthday(birthday);
            }
            if (location != null) {
                user.setLocation(location);
            }
            if (school != null) {
                user.setSchool(school);
            }
            if (introduction != null) {
                user.setIntroduction(introduction);
            }
            if (backgroundImage != null) {
                user.setBackgroundImage(backgroundImage);
            }

            user.setUpdatedAt(LocalDateTime.now()); // Update the timestamp

            // Save the updated user
            User updatedUser = userRepository.save(user);

            // If nickname or avatarUrl is updated, start an async task to update related conversations
            if (nickname != null || avatarUrl != null) {
                updateRelatedConversationsAsync(userId, nickname, avatarUrl);
            }

            return updatedUser;
        } else {
            // If user is not found, return null
            return null;
        }
    }


    @Async
    public void updateRelatedConversationsAsync(Long userId, String newNickname, String newAvatarUrl) {
        CompletableFuture.runAsync(() -> {
            List<Conversation> conversations = conversationRepository.findByTargetId(userId);
            List<Comment> comments = commentRepository.findByUserId(userId);
            List<Comment> replyComments = commentRepository.findByReplyTo(userId);
            List<Post> posts = postRepository.updateuser(userId);
            for (Conversation conversation : conversations) {
                if (newNickname != null) {
                    conversation.setTargetName(newNickname);
                }
                if (newAvatarUrl != null) {
                    conversation.setTargetAvatar(newAvatarUrl);
                }
            }
            conversationRepository.saveAll(conversations);
            for (Comment comment : comments) {
                if (newNickname != null) {
                    comment.setUserName(newNickname);
                }
                if (newAvatarUrl != null) {
                    comment.setAvatar(newAvatarUrl);
                }
            }
            commentRepository.saveAll(comments);
            for (Comment comment : replyComments) {
                if (newNickname != null) {
                    comment.setReplyToName(newNickname);
                }
            }
            commentRepository.saveAll(replyComments);
            for (Post post : posts) {
                if (newNickname != null) {
                    post.setNickname(newNickname);
                }
            }
            postRepository.saveAll(posts);
        });
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public List<Long> findByNickNames(List<String> mentionedUsers) {
        return userRepository.findUserIdsByNicknames(mentionedUsers);
    }

    public Page<User> searchUsers(String username, String userId,int page, int size) {
        if(userId != null){
            Optional<User> user = userRepository.findByUserID(userId);
            return user.<Page<User>>map(value -> new PageImpl<>(List.of(value), Pageable.ofSize(size).withPage(page), 1)).orElseGet(() -> new PageImpl<>(List.of(), Pageable.ofSize(size).withPage(page), 0));
        }
        return userRepository.findByNicknameContaining(username, Pageable.ofSize(size).withPage(page));
    }

    public OtherUserInfoDTO getOtherUserInfoWithUser(Long id, Long myId) {
        Optional<User> optionalUser = userService.getUserProfile(id);
        if (!optionalUser.isPresent()) {
            throw new RuntimeException("User not found with id: " + id);
        }

        Optional<Follow> my2other = followService.findfollow(id, myId);
        Optional<Follow> other2my = followService.findfollow(myId, id);
        int followerStatus = 0; // 0: 未关注
        if (my2other.isPresent() && other2my.isPresent()) {
            followerStatus = 2; // 互关
        } else if (my2other.isPresent()) {
            followerStatus = 1; // 我关注了他
        }

        int issuePostCount = postRepository.countPostsByUserId(id);
        int issueActivityCount = activityRepository.countActivitiesByCreatorId(id);
        int issueVideoCount = videoRepository.countVideosByUserId(id);

        int collectPostCount = userBehaviorLogRepository.countCollectsByUserIdAndContentType(id, "Post");
        int collectActivityCount = userBehaviorLogRepository.countCollectsByUserIdAndContentType(id, "Activity");
        int collectVideoCount = userBehaviorLogRepository.countCollectsByUserIdAndContentType(id, "Video");

        OtherUserInfoDTO dto = new OtherUserInfoDTO();
        dto.setUser(optionalUser.get());
        dto.setFollowerStatus(followerStatus);
        dto.setIssuePostCount(issuePostCount);
        dto.setIssueActivityCount(issueActivityCount);
        dto.setIssueVideoCount(issueVideoCount);
        dto.setCollectPostCount(collectPostCount);
        dto.setCollectActivityCount(collectActivityCount);
        dto.setCollectVideoCount(collectVideoCount);

        return dto;
    }
}

