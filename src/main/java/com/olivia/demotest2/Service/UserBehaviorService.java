package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.UserBehaviorLog;
import com.olivia.demotest2.repository.UserBehaviorLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserBehaviorService {

    @Autowired
    private UserBehaviorLogRepository userBehaviorLogRepository;

    // Method to log user interaction with a post
    public void logUserInteraction(Long userId, Long contentId, String interactionType, String contentType) {
        UserBehaviorLog userBehaviorLog = new UserBehaviorLog();
        userBehaviorLog.setUserId(userId);
        userBehaviorLog.setContentId(contentId);
        userBehaviorLog.setContentType(contentType);
        userBehaviorLog.setInteractionType(interactionType);
        userBehaviorLog.setCreatedAt(LocalDateTime.now());
        userBehaviorLog.setUpdatedAt(LocalDateTime.now());

        // Save the log entry
        userBehaviorLogRepository.save(userBehaviorLog);
    }


    // Method to delete a user interaction, returns true if deleted, false if it doesn't exist
    public boolean deleteUserInteraction(Long userId, Long contentId, String interactionType, String contentType) {
        // Find the interaction log by userId, contentId, and interactionType
        Optional<UserBehaviorLog> logEntry = userBehaviorLogRepository.findByUserIdAndContentIdAndInteractionTypeAndContentType(userId, contentId, interactionType, contentType);

        if (logEntry.isPresent()) {
            // If the log exists, delete it
            userBehaviorLogRepository.delete(logEntry.get());
            return true;
        } else {
            // Log entry does not exist
            return false;
        }
    }

    /**
     * Get a list of contentIds that the user has interacted with (liked, viewed, etc.).
     */
    public List<Long> getUserInteractedContentIds(Long userId, String contentType) {
        return userBehaviorLogRepository.findByUserIdAndContentType(userId, contentType)
                .stream()
                .map(UserBehaviorLog::getContentId) // Map to contentIds
                .collect(Collectors.toList());
    }

    // 根据 userId、contentId 和 interactionType 查询是否存在该条 Activity 类型的记录
    public boolean isActivityBehaviorExist(Long userId, Long contentId, String interactionType) {
        return userBehaviorLogRepository.existsByUserIdAndContentIdAndInteractionTypeAndContentType(userId, contentId, interactionType);
    }
}
