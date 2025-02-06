package com.olivia.demotest2.controller;

import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.dto.ActivityDetailsDTO;
import com.olivia.demotest2.Service.ActivityService;
import com.olivia.demotest2.Service.UserBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/activities")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserBehaviorService userBehaviorService;

    // 发布新活动 (Create a new activity)
    @PostMapping
    public ResponseEntity<Activity> createActivity(
            @RequestPart(value = "activity", required = true) Activity activity,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws IOException {

        return ResponseEntity.ok(activityService.createActivity(activity, files));
    }

    // 修改活动 (Update an activity)
    @PutMapping("/{id}")
    public ResponseEntity<Activity> updateActivity(
            @PathVariable Long id,
            @RequestPart(value = "updatedActivity", required = true) Activity updatedActivity,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws IOException {

        return ResponseEntity.ok(activityService.updateActivity(id, updatedActivity, files));
    }

    // 删除活动 (Delete an activity)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteActivity(@PathVariable Long id, @RequestParam Long userId) {
        String result = activityService.deleteActivity(id, userId);

        if (result.equals("活动已成功取消")) {
            return ResponseEntity.ok(result); // Success
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result); // Error
        }
    }

    //查询所有我创建的活动
    @GetMapping("/created-by/{userId}")
    public ResponseEntity<List<Activity>> getActivitiesByCreator(@PathVariable Long userId) {
        List<Activity> activities = activityService.getActivitiesByCreator(userId);

        if (activities.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(activities); // No activities found
        } else {
            return ResponseEntity.ok(activities); // Return the list of activities
        }
    }

    // 查询活动详情 (Get the details of a specific activity)
    @GetMapping("/{id}")
    public ResponseEntity<?> getActivityDetails(@PathVariable Long id) {
        try {
            // Fetch activity details using the service method
            ActivityDetailsDTO activity = activityService.getActivityDetails(id);
            return ResponseEntity.ok(activity);
        } catch (RuntimeException e) {
            // Print error message to the console or log it
            System.err.println("Error fetching activity details: " + e.getMessage());

            // Return a bad request response with the exception message
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Endpoint to collect an Activity收藏活动
    @PostMapping("/{activityId}/collect")
    public ResponseEntity<String> collectActivity(@PathVariable Long activityId, @RequestParam Long userId) {
        String response = activityService.collectActivity(userId, activityId);
        if (response.equals("活动收藏成功！")) {
            return ResponseEntity.ok("活动收藏成功！");
        }else{
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    //Undo collect activity
    @PostMapping("/{activityId}/undo-collect")
    public ResponseEntity<String> undoCollectActivity(
            @RequestParam Long userId,
            @PathVariable Long activityId) {
        String result = activityService.undoCollectActivity(userId, activityId);
        return ResponseEntity.ok(result);
    }

    // Endpoint to get all posts collected by a user 获取所有我收藏的活动
    @GetMapping("/collection")
    public ResponseEntity<List<ActivityDetailsDTO>> getAllCollectedActivities(@RequestParam Long userId) {
        List<Long> collectedActivities = activityService.getAllCollectedActivities(userId);
        if (collectedActivities.isEmpty()) {
            return ResponseEntity.noContent().build(); // If no posts are collected
        }else{
            List<ActivityDetailsDTO> activities = new ArrayList<>();
            for (Long id : collectedActivities) {
                activities.add(activityService.getActivityDetails(id));
            }
            return ResponseEntity.ok(activities);
        }
    }

    // Endpoint to get all posts collected by a user 获取所有我收藏的活动
    @GetMapping("/interacted")
    public ResponseEntity<List<ActivityDetailsDTO>> getInteractedActivities(@RequestParam Long userId, @RequestParam String type) {
        List<Long> collectedActivities = activityService.getInteractedActivities(userId, type);
        if (collectedActivities.isEmpty()) {
            return ResponseEntity.noContent().build(); // If no posts are collected
        }else{
            List<ActivityDetailsDTO> activities = new ArrayList<>();
            for (Long id : collectedActivities) {
                activities.add(activityService.getActivityDetails(id));
            }
            return ResponseEntity.ok(activities);
        }
    }

    //点赞活动
    @PostMapping("/{id}/like")
    public ResponseEntity<String> likeActivity(@PathVariable Long id, @RequestParam Long userId) {
        // Log the "like" interaction
        userBehaviorService.logUserInteraction(userId, id, "like", "Activity");

        activityService.incrementLikes(id);

        // Perform additional actions (e.g., update like count, etc.)
        return ResponseEntity.ok("Activity liked successfully!");
    }

    // Endpoint for when a user views an activity 浏览活动
    @PostMapping("/{id}/view")
    public ResponseEntity<String> viewActivity(@PathVariable Long id, @RequestParam Long userId) {
        // Log the "view" interaction
        userBehaviorService.logUserInteraction(userId, id, "view", "Activity");

        activityService.incrementViews(id);

        // Perform additional actions (e.g., update view count, etc.)
        return ResponseEntity.ok("Activity viewed successfully!");
    }

    //过滤活动
    @GetMapping("/filter")
    public ResponseEntity<?> filterEvents(
            @RequestParam(required = true) String bigCategory,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Boolean isFree,
            @RequestParam(required = false) Boolean isFull,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Boolean distance) {

        List<ActivityDetailsDTO> events = activityService.filterEvents(bigCategory, category, city, startDate, endDate, isFree, isFull, distance, latitude, longitude);
        return ResponseEntity.ok(events);
    }
}
