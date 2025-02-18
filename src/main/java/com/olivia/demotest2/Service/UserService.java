package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.Conversation;
import com.olivia.demotest2.entity.User;
import com.olivia.demotest2.repository.ConversationRepository;
import com.olivia.demotest2.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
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
            user.setNickname(nickname);
            user.setAvatarUrl(avatarUrl);
            user.setUpdatedAt(LocalDateTime.now());
            user.setGender(gender);
            user.setBirthday(birthday);
            user.setLocation(location);
            user.setSchool(school);
            user.setIntroduction(introduction);
            user.setBackgroundImage(backgroundImage);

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
            for (Conversation conversation : conversations) {
                if (newNickname != null) {
                    conversation.setTargetName(newNickname);
                }
                if (newAvatarUrl != null) {
                    conversation.setTargetAvatar(newAvatarUrl);
                }
            }
            conversationRepository.saveAll(conversations);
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
}
