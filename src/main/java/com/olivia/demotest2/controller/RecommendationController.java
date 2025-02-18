package com.olivia.demotest2.controller;

import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.Post;
import com.olivia.demotest2.Service.RecommendationService;
import com.olivia.demotest2.Service.UserBehaviorService;
import com.olivia.demotest2.utils.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

//@RestController
//@RequestMapping("/recommendations")
//public class RecommendationController {
//
//    @Autowired
//    private RecommendationService recommendationService;
//
//    @GetMapping
//    public ResponseEntity<List<Post>> getRecommendations(@RequestParam Long userId) {
//        // Get the recommendations from the service (which now returns List<Post>)
//        List<Post> recommendations = recommendationService.getRecommendations(userId);
//
//        // Return the list of posts in the response
//        return ResponseEntity.ok(recommendations);
//    }
//}

@RestController
@RequestMapping("/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private UserBehaviorService userBehaviorService;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * 获得推荐帖子
     * @param city
     * @return
     */
    @GetMapping
    public ResponseEntity<List<Post>> getRecommendations(@RequestParam String city) {
        // Fetch the recommendations based on the city name
        List<Post> recommendations = recommendationService.getRecommendations(city);
        return ResponseEntity.ok(recommendations);
    }

    /**
     * 根据城市获得活动推荐
     * @param city
     * @param page
     * @param size
     * @return
     */
    @Operation(summary = "Get activity recommendations based on city",
            description = "Fetches activity recommendations for a given city, with pagination. Returns 100 activities (20 on each page) based on user preferences and city location.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully fetched activity recommendations"),
            @ApiResponse(responseCode = "400", description = "Invalid city parameter")
    })
    @GetMapping("/activity")
    public ResponseEntity<Page<Activity>> getActRecommendations(@Parameter(description = "City name to fetch activity recommendations for") @RequestParam String city,
                                                                @Parameter(description = "Page Number to be viewed") @RequestParam int page,
                                                                @Parameter(description = "Page size (how many activities per page)") @RequestParam int size) {
        // Fetch the recommendations based on the city name
        Page<Activity> recommendations = recommendationService.getActRecommendations(city, page, size);
        return ResponseEntity.ok(recommendations);
    }

    // Endpoint to get collaborative recommendations based on content interaction
//    @GetMapping("/collaborative")
//    public ResponseEntity<List<Post>> getCollaborativeRecommendations(HttpServletRequest request) {
//
//        String token = request.getHeader("token");
//        Long userId = jwtTokenProvider.getUserIdFromToken(token);
//        // Step 1: Get the contentIds that the user has interacted with
//        List<Long> contentIds = userBehaviorService.getUserInteractedContentIds(userId, "Post");
//
//        // If no contentIds are found for the user, return an empty list or an appropriate response
//        if (contentIds.isEmpty()) {
//            return ResponseEntity.noContent().build(); // or handle this case appropriately
//        }
//
//        // Step 2: Get collaborative recommendations based on the contentIds
//        List<Long> recommendedContentIds = recommendationService.getCollaborativeRecommendations(contentIds);
//
//        // Step 3: Retrieve the posts associated with the recommended contentIds
//        List<Post> recommendedPosts = recommendationService.findPostsByIds(recommendedContentIds);
//
//        return ResponseEntity.ok(recommendedPosts);
//    }

    /**
     * 获得协同推荐活动
     * @param request
     * @return
     */
    @Operation(summary = "Get Collaborative Activity Recommendations",
            description = "This endpoint returns a list of collaborative activity recommendations based on user behavior logs.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the recommendations"),
            @ApiResponse(responseCode = "204", description = "No content available for recommendations"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/collaborative/activity")
    public ResponseEntity<List<Activity>> getCollaborativeRecommendations(HttpServletRequest request) {
        // Extract user ID from the JWT token
        String token = request.getHeader("token");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        // Step 1: Get collaborative recommendations based on user behavior
        List<Activity> recommendedActivities = recommendationService.getCollaborativeRecommendations(userId);

        // If no recommendations are found, return no content
        if (recommendedActivities.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        // Return the recommended activities as a response
        return ResponseEntity.ok(recommendedActivities);
    }



//    @GetMapping("/collaborative/activity")
//    public ResponseEntity<List<Activity>> getActCollaborativeRecommendations(HttpServletRequest request) {
//
//        // Extract user ID from the JWT token
//        String token = request.getHeader("token");
//        Long userId = jwtTokenProvider.getUserIdFromToken(token);
//
//        // Step 1: Get the contentIds that the user has interacted with
//        List<Long> contentIds = userBehaviorService.getUserInteractedContentIds(userId, "Activity");
//
//        // If no contentIds are found for the user, return an empty list or an appropriate response
//        if (contentIds.isEmpty()) {
//            System.out.println("User has not interacted with any content yet, so no recommendations available!");
//            return ResponseEntity.noContent().build(); // No activities found for the user
//        }
//
//        // Step 2: Retrieve the lastActivityId stored in the Redis cache for pagination
//        Long lastActivityId = recommendationService.getLastActivityIdFromCache(userId);
//
//        // Step 3: Get collaborative recommendations based on the contentIds and lastActivityId
//        List<Long> recommendedContentIds = recommendationService.getActCollaborativeRecommendations(contentIds, lastActivityId);
//
//        // Step 4: Retrieve the activities associated with the recommended contentIds
//        List<Activity> recommendedActivities = recommendationService.findActivitiesByIds(recommendedContentIds);
//
//        // Sort the activities by id in ascending order
//        recommendedActivities.sort(Comparator.comparingLong(Activity::getId));
//
//        // Step 5: Select the first 4 activities (or however many are needed) from the sorted list
//        List<Activity> selectedActivities = recommendedActivities.stream()
//                .filter(activity -> activity.getId() > (lastActivityId != null ? lastActivityId : 0))
//                .limit(4)
//                .collect(Collectors.toList());
//
//        // Step 6: Store the last ActivityId to remember where the pagination should start for the next request
//        if (!selectedActivities.isEmpty()) {
//            Long lastId = selectedActivities.get(selectedActivities.size() - 1).getId();
//            recommendationService.storeLastActivityIdInCache(userId, lastId);
//        }
//
//        return ResponseEntity.ok(selectedActivities);
//    }
//    @GetMapping("/collaborative/activity")
//    public ResponseEntity<List<Activity>> getActCollaborativeRecommendations(HttpServletRequest request) {
//
//        String token = request.getHeader("token");
//        Long userId = jwtTokenProvider.getUserIdFromToken(token);
//        // Step 1: Get the contentIds that the user has interacted with
//        List<Long> contentIds = userBehaviorService.getUserInteractedContentIds(userId, "Activity");
//
//        // If no contentIds are found for the user, return an empty list or an appropriate response
//        if (contentIds.isEmpty()) {
//            return ResponseEntity.noContent().build(); // or handle this case appropriately
//        }
//
//        // Step 2: Retrieve the lastActivityId stored in the Redis cache for pagination
//        Long lastActivityId = recommendationService.getLastActivityIdFromCache(userId);
//
//        // Step 3: Get collaborative recommendations based on the contentIds and lastActivityId
//        List<Long> recommendedContentIds = recommendationService.getActCollaborativeRecommendations(contentIds, lastActivityId);
//
//        // Step 4: Retrieve the activities associated with the recommended contentIds
//        List<Activity> recommendedActivities = recommendationService.findActivitiesByIds(recommendedContentIds);
//
//        // Step 5: Store the last ActivityId to remember where the pagination should start for the next request
//        recommendationService.storeLastActivityIdInCache(userId, recommendedActivities);
//
//        return ResponseEntity.ok(recommendedActivities);
//    }
}
