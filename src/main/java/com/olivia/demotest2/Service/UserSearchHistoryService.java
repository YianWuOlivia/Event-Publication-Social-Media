package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.UserSearchHistory;
import com.olivia.demotest2.repository.UserSearchHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserSearchHistoryService {

    @Autowired
    private UserSearchHistoryRepository userSearchHistoryRepository;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // Redis key prefix for user search history cache
    private static final String USER_SEARCH_HISTORY_PREFIX = "user_search_history:";

    // Number of search terms to keep in Redis (e.g., last 100 searches)
    private static final int MAX_HISTORY_SIZE = 100;

    // Save user search history (both in DB and Redis)
    public void saveUserSearchHistory(Long userId, String searchTerm) {

        // Check if the search term already exists for the user
        UserSearchHistory existingHistory = userSearchHistoryRepository.findByUserIdAndSearchTerm(userId, searchTerm);

        if (existingHistory != null) {
            // If the search term already exists, update the createdAt field to now
            existingHistory.setCreatedAt(LocalDateTime.now());
            userSearchHistoryRepository.save(existingHistory);
        } else {
            // If the search term doesn't exist, create a new entry
            UserSearchHistory newHistory = new UserSearchHistory(userId, searchTerm);
            newHistory.setCreatedAt(LocalDateTime.now());
            userSearchHistoryRepository.save(newHistory);
        }
    }

    // Get user search history from Redis (or database if not found in Redis)
    public List<String> getUserSearchHistory(Long userId) {

            List<UserSearchHistory> dbHistory = userSearchHistoryRepository.findByUserIdOrderByCreatedAtDesc(userId);

            // Convert the list of UserSearchHistory to a list of Strings (search terms)
            List<String> searchHistory = dbHistory.stream()
                    .map(UserSearchHistory::getSearchTerm)
                    .collect(Collectors.toList());

            return searchHistory;
    }

    public void deleteUserSearchHistory(Long userId, String searchTerm) {
        // Delete the UserSearchHistory by userId and searchTerm
        userSearchHistoryRepository.deleteByUserIdAndSearchTerm(userId, searchTerm);
    }

    public void deleteAllUserSearchHistory(Long userId) {
        userSearchHistoryRepository.deleteByUserId(userId);
    }

}
