package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.Post;
import com.olivia.demotest2.repository.ActivityRepository;
import com.olivia.demotest2.repository.PostRepository;
import com.olivia.demotest2.repository.UserBehaviorLogRepository;
import com.olivia.demotest2.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

//    @Autowired
//    private UserRepository userRepository;  // Assuming you have a UserRepository to get user data
//
//    @Autowired
//    private PostRepository postRepository; // Changed to PostRepository to fetch posts
//
//    @Autowired
//    private RedisTemplate<String, List<Post>> redisTemplate;
//
//    // 获取推荐内容
//    public List<Post> getRecommendations(Long userId) {
//        // 从缓存中获取推荐结果
//        String cacheKey = "recommendation:" + userId;
//        List<Post> recommendations = redisTemplate.opsForValue().get(cacheKey);
//
//        if (recommendations == null || recommendations.isEmpty()) {
//            // 如果缓存没有，则重新计算推荐结果
//            recommendations = calculateRecommendations(userId);
//            redisTemplate.opsForValue().set(cacheKey, recommendations, 1, TimeUnit.HOURS);
//        }
//
//        return recommendations;
//    }
//
//    // 规则推荐计算逻辑
//    private List<Post> calculateRecommendations(Long userId) {
//        // 获取用户的城市
//        String userCity = getUserCity(userId);
//
//        // 使用分页获取同一城市的热度前100的帖子
//        Pageable pageable = PageRequest.of(0, 100); // Get the top 100 posts (first page with 100 results)
//        return postRepository.findTop100PostsByCityOrderByHeat(userCity, pageable);
//    }
//
//    // 获取用户所在城市
//    private String getUserCity(Long userId) {
//        // Assuming you have a User entity with a city field
//        return userRepository.findById(userId)
//                .map(user -> user.getCity())
//                .orElseThrow(() -> new RuntimeException("User not found"));
//    }
@Autowired
private UserRepository userRepository;

//    @Autowired
//    private PostRepository postRepository;
//
////    @Autowired
////    private RedisTemplate<String, List<Post>> redisTemplate;  // Using List<Post> in the RedisTemplate
//
//    // Get recommendations for a user
//    // 获取推荐内容
//    public List<Post> getRecommendations(Long userId) {
//        // Directly fetch recommendations from the database
//        return calculateRecommendations(userId);
//    }
//
//    // Calculate recommendations based on the user's city
//    private List<Post> calculateRecommendations(Long userId) {
//        // Get user's city
//        String userCity = getUserCity(userId);
//
//        // Get the top 100 posts in the user's city
//        Pageable pageable = PageRequest.of(0, 100); // Get top 100 posts (first page with 100 results)
//        return postRepository.findTop100PostsByCityOrderByHeat(userCity, pageable);
//    }
//
//    // Get the city of the user
//    private String getUserCity(Long userId) {
//        return userRepository.findById(userId)
//                .map(user -> user.getCity())
//                .orElseThrow(() -> new RuntimeException("User not found"));
//    }

@Autowired
private PostRepository postRepository; // Changed to PostRepository to fetch posts

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private UserBehaviorLogRepository userBehaviorLogRepository; // UserBehaviorLogRepository for behavior-based recommendations

    public List<Activity> getCollaborativeRecommendations(Long userId) {
        // Step 1: Get contentIds that the user has interacted with
        List<Long> userContentIds = userBehaviorLogRepository.findDistinctContentIdsByUserIdAndContentType(userId, "Activity");

        List<Activity> recommendedActivities = new ArrayList<>();

        if (!userContentIds.isEmpty()) {
            // Step 2: Find other users who have interacted with the same activities
            List<Long> similarUsers = userBehaviorLogRepository.findSimilarUsersByContentIds(userContentIds, userId, "Activity");

            // Step 3: Find activities that similar users interacted with, excluding the ones the current user has already interacted with
            List<Long> recommendedActivityIds = userBehaviorLogRepository.findRecommendedActivitiesForUsers(similarUsers, userContentIds, "Activity");

            if (!recommendedActivityIds.isEmpty()) {
                // Fetch activity details from recommended activity ids
                recommendedActivities = activityRepository.findAllById(recommendedActivityIds);

                // Randomize the recommended activities
                Collections.shuffle(recommendedActivities);
            }
        }

        // Step 4: If fewer than 4 activities are recommended, fill the gap with random activities from the database
        int recommendationSize = recommendedActivities.size();
        if (recommendationSize < 4) {
            // Combine exclusion lists (user interacted + already recommended activities)
            Set<Long> exclusionSet = new HashSet<>(userContentIds);
            recommendedActivities.forEach(activity -> exclusionSet.add(activity.getId()));

            // Fetch additional random activities, excluding already considered content
            List<Activity> additionalActivities = activityRepository.findRandomActivitiesExcluding(
                    new ArrayList<>(exclusionSet), PageRequest.of(0, 4 - recommendationSize)
            );

            recommendedActivities.addAll(additionalActivities);
        }

        // Ensure exactly 4 activities are returned (limit the list if necessary)
        return recommendedActivities.stream().limit(4).collect(Collectors.toList());
    }
    //get post collaborative recommendations
//    public List<Long> getCollaborativeRecommendations(List<Long> contentIds) {
//        // Assuming UserBehaviorLogRepository has the required query for collaborative filtering
//        return userBehaviorLogRepository.findCollaborativeRecommendations(contentIds, "Post");
//    }

//    public List<Long> getActCollaborativeRecommendations(List<Long> contentIds) {
//        // Assuming UserBehaviorLogRepository has the required query for collaborative filtering
//        return userBehaviorLogRepository.findCollaborativeRecommendations(contentIds, "Activity");
//    }


    // Use Redis to store or fetch the last activity ID when fetching recommendations
//    public List<Long> getActCollaborativeRecommendations(List<Long> contentIds, Long lastActivityId) {
//        if (lastActivityId == null) {
//            // First request, get the first 4 activities
//            return userBehaviorLogRepository.findCollaborativeRecommendations(contentIds, "Activity", 0L, 4);
//        } else {
//            // Fetch activities after the last returned activity
//            return userBehaviorLogRepository.findCollaborativeRecommendations(contentIds, "Activity", lastActivityId, 4);
//        }
//    }

    // Fetch last seen activity ID from cache
//    @Cacheable(value = "lastActivityIdCache", key = "#userId")
//    public Long getLastActivityIdFromCache(Long userId) {
//        Object cachedValue = redisTemplate.opsForValue().get(userId.toString());
//        if (cachedValue != null) {
//            return Long.parseLong(cachedValue.toString());
//        }
//        return null;  // If no cache, return null
//    }
//
//    // Store the last activity ID to cache for pagination
//    @CachePut(value = "lastActivityIdCache", key = "#userId")
//    public Long storeLastActivityIdInCache(Long userId, Long lastActivityId) {
//        redisTemplate.opsForValue().set(userId.toString(), lastActivityId.toString());
//        return lastActivityId;
//    }
//
//    // Get collaborative recommendations based on user interactions and last activity ID
//    public List<Long> getActCollaborativeRecommendations(List<Long> contentIds, Long lastActivityId) {
//        int limit = 4;  // Always return 4 activities at a time
//        return userBehaviorLogRepository.findCollaborativeRecommendations(contentIds, "Activity", lastActivityId, limit);
//    }

    /**
     * Retrieve posts by a list of IDs.
     */
    public List<Post> findPostsByIds(List<Long> contentIds) {
        return postRepository.findAllById(contentIds);
    }

    public List<Activity> findActivitiesByIds(List<Long> contentIds) {
        return activityRepository.findAllById(contentIds);
    }

    // Get recommendations based on city
    public List<Post> getRecommendations(String city) {
        // Fetch posts based on city and return the results
        return calculateRecommendations(city);
    }

    // Rule-based recommendation logic
    private List<Post> calculateRecommendations(String city) {
        // Use pagination to get the top 100 posts in the given city
        Pageable pageable = PageRequest.of(0, 100); // Get top 100 posts (first page with 100 results)
        return postRepository.findTop100PostsByCityOrderByHeat(city, pageable);
    }

//    public Page<Activity> getActRecommendations(String city, int startPage, int totalPages, int pageSize) {
//        // Fetch posts based on city and return the results
//        return calculateActRecommendations(city, startPage, totalPages, pageSize);
//    }
public Page<Activity> getActRecommendations(String city, int page, int size) {
    Pageable pageable = PageRequest.of(page, size);
    return activityRepository.findTop100ActivitiesByCityOrderByHeat(city, pageable);
}

    // Rule-based recommendation logic
    private Page<Activity> calculateActRecommendations(String city, int startPage, int totalPages, int pageSize) {
//        List<Activity> allActivities = new ArrayList<>();
//        Pageable pageable = PageRequest.of(startPage, pageSize); // Default: start from page 0 with 20 posts per page
//
//        // Fetch activities for the required pages and collect them
//        for (int i = startPage; i < totalPages; i++) {
//            Pageable pageRequest = PageRequest.of(i, pageSize);
//            Page<Activity> activityPage = activityRepository.findTop100ActivitiesByCityOrderByHeat(city, pageRequest);
//            allActivities.addAll(activityPage.getContent()); // Collect posts from each page
//        }
//
//        // Wrap the result into a Page object and return it
//        return new PageImpl<>(allActivities, pageable, allActivities.size());
        // Create a Pageable object to fetch activities from the database for the required page
        Pageable pageable = PageRequest.of(startPage, pageSize); // Default: start from page 0 with 20 posts per page

        // Fetch activities for the required page
        Page<Activity> activityPage = activityRepository.findTop100ActivitiesByCityOrderByHeat(city, pageable);

        // Return the fetched activities as a Page object
        return activityPage;
    }
}


