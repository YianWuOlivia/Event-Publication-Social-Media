package com.olivia.demotest2.controller;

import com.olivia.demotest2.common.BaseContext;
import com.olivia.demotest2.dto.ActivityWithStatusDTO;
import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.dto.ActivityDetailsDTO;
import com.olivia.demotest2.dto.ActivityDetailsWithStatusDTO;
import com.olivia.demotest2.Service.ActivityService;
import com.olivia.demotest2.Service.UserBehaviorService;
import com.olivia.demotest2.entity.Post;
import com.olivia.demotest2.entity.UserBehaviorLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.TableGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/activities")
@Tag(name = "Activity Controller", description = "活动相关接口")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserBehaviorService userBehaviorService;

    // 发布新活动 (Create a new activity)
    /**
     * 发布一个活动
     * @param activity
     * @param files
     * @return
     * @throws IOException
     */
    @PostMapping()
    public ResponseEntity<?> createActivity(
            @RequestPart(value = "activity", required = true) Activity activity,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws IOException {
        Activity a = activityService.createActivity(activity, files);
        if (a != null) {
            return ResponseEntity.status(HttpStatus.CREATED).body(a);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("无法找到您输入的活动地址，请重试！");
        }
    }

    // 修改活动 (Update an activity)
    /**
     * 修改活动
     * @param id
     * @param updatedActivity
     * @param files
     * @return
     * @throws IOException
     */
    @PutMapping("/{id}")
    public ResponseEntity<Activity> updateActivity(
            @PathVariable Long id,
            @RequestPart(value = "updatedActivity", required = true) Activity updatedActivity,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws IOException {

        return ResponseEntity.ok(activityService.updateActivity(id, updatedActivity, files));
    }

    // 删除活动 (Delete an activity)
    /**
     * 删除活动
     * @param id
     * @param userId
     * @return
     */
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
    /**
     * 查询我创建的活动
     * @param userId
     * @return
     */
    @GetMapping("/created-by/{userId}")
    public ResponseEntity<List<Activity>> getActivitiesByCreator(@PathVariable Long userId) {
        List<Activity> activities = activityService.getActivitiesByCreator(userId,Pageable.unpaged()).getContent();

        if (activities.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(activities); // No activities found
        } else {
            return ResponseEntity.ok(activities); // Return the list of activities
        }
    }

    // 查询活动详情 (Get the details of a specific activity)
    /**
     * 查询活动详情
     * @param id
     * @param userId
     * @return
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getActivityDetails(@PathVariable Long id, @RequestParam Long userId) {
        try {
            // Fetch activity details using the service method
            ActivityDetailsDTO activity = activityService.getActivityDetails(id);
            boolean isCollected= userBehaviorService.isActivityBehaviorExist(userId,id,"collect");
            boolean isRegister= userBehaviorService.isActivityBehaviorExist(userId,id,"register");
            ActivityDetailsWithStatusDTO activityDetailsWithStatusDTO=new ActivityDetailsWithStatusDTO(activity,isCollected,isRegister);
            return ResponseEntity.ok(activityDetailsWithStatusDTO);
        } catch (RuntimeException e) {
            // Print error message to the console or log it
            System.err.println("Error fetching activity details: " + e.getMessage());

            // Return a bad request response with the exception message
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Endpoint to collect an Activity收藏活动
    /**
     * 收藏活动
     * @param activityId
     * @param userId
     * @return
     */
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
    /**
     * 取消收藏活动
     * @param userId
     * @param activityId
     * @return
     */
    @PostMapping("/{activityId}/undo-collect")
    public ResponseEntity<String> undoCollectActivity(
            @RequestParam Long userId,
            @PathVariable Long activityId) {
        String result = activityService.undoCollectActivity(userId, activityId);
        return ResponseEntity.ok(result);
    }

    // Endpoint to get all posts collected by a user 获取所有我收藏的活动
    /**
     * 获取所有我收藏的活动
     * @param userId
     * @return
     */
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

    // Endpoint to get all posts collected by a user 获取所有互动过的活动
    /**
     * 获取所有我互动过的活动
     * @param userId
     * @param type
     * @return
     */

    @GetMapping("/interacted")
    public ResponseEntity<Page<ActivityWithStatusDTO>> getInteractedActivities(@RequestParam Long userId, @RequestParam String type,
            @RequestParam(defaultValue = "0") int page,   // 页码
            @RequestParam(defaultValue = "10") int size) {

        // 创建分页请求对象
        Pageable pageable = PageRequest.of(page, size);
        // 获取用户互动的活动 ID 列表，并传递分页参数
        Page<Long> collectedActivities = activityService.getInteractedActivities(userId, type, pageable);
        if (collectedActivities.isEmpty()) {
            return ResponseEntity.noContent().build(); // If no posts are collected
        }else{
            List<ActivityWithStatusDTO> activities = new ArrayList<>();
            for (Long id : collectedActivities) {
                // 获取用户对活动的行为
                boolean isCollected = userBehaviorService.isActivityBehaviorExist(userId, id, "collect");
                boolean isRegistered = userBehaviorService.isActivityBehaviorExist(userId, id, "register");
                boolean isCancelled = userBehaviorService.isActivityBehaviorExist(userId, id, "cancel_registration");
                System.out.println("Activity ID: " + id + ", Collected: " + isCollected + ", Registered: " + isRegistered + ", Cancelled: " + isCancelled);
                if(!isCollected&&!isRegistered&&!isCancelled) {
                    continue;
                }
                activities.add(new ActivityWithStatusDTO(activityService.getActivityDetails(id).getActivity(),isCollected,isRegistered,isCancelled));
            }
            return ResponseEntity.ok(new PageImpl<>(activities, pageable, collectedActivities.getTotalElements()));
        }
    }

    //点赞活动
    /**
     * 点赞活动
     * @param id
     * @param userId
     * @return
     */
    @PostMapping("/{id}/like")
    public ResponseEntity<String> likeActivity(@PathVariable Long id, @RequestParam Long userId) {
        // Log the "like" interaction

        activityService.incrementLikes(id);

        userBehaviorService.logUserInteraction(userId, id, "like", "Activity");

        // Perform additional actions (e.g., update like count, etc.)
        return ResponseEntity.ok("Activity liked successfully!");
    }

    // Endpoint for when a user views an activity 浏览活动
    /**
     * 浏览活动
     * @param id
     * @param userId
     * @return
     */
    @PostMapping("/{id}/view")
    public ResponseEntity<String> viewActivity(@PathVariable Long id, @RequestParam Long userId) {
        // Log the "view" interaction

        activityService.incrementViews(id);

        userBehaviorService.logUserInteraction(userId, id, "view", "Activity");

        // Perform additional actions (e.g., update view count, etc.)
        return ResponseEntity.ok("Activity viewed successfully!");
    }

    //过滤活动
    /**
     * 过滤活动
     * @param bigCategory
     * @param category
     * @param city
     * @param startDate
     * @param endDate
     * @param isFree
     * @param isFull
     * @param latitude
     * @param longitude
     * @param distance
     * @return
     */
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

    //根据用户id查询当前用户发布的活动
    /**
     * 根据用户id查询当前用户发布的活动
     * @param page
     * @param size
     * @return
     */
    @GetMapping("/createdby/{userId}")
    @Operation(summary = "根据用户id查询当前用户发布的活动")
    @ApiResponse(
            responseCode = "200",
            description = "获取成功",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Page.class)
            )
    )
    public ResponseEntity<Page<Activity>> getActivitiesByCreator1(@RequestParam(required = true) @Parameter(description = "页码") Integer page,
                                                                 @Parameter(description = "每页数量") @RequestParam(required = true) int size) {
        Pageable pageable = PageRequest.of(page, size);
        Long currentId = BaseContext.getCurrentId();
        Page<Activity> activities = activityService.getActivitiesByCreator(currentId,pageable);
        return ResponseEntity.ok(activities);
    }

    /**
     * 分页获取当前用户收藏的活动
     * @param page
     * @param size
     * @return
     */
    @Operation(summary = "分页获取当前用户收藏的活动")
    @GetMapping("/collected")
    @ApiResponse(
            responseCode = "200",
            description = "获取成功",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Page.class)
            )
    )
    public ResponseEntity<Page<Activity>> getCollectedActivities(
            @RequestParam(defaultValue = "0") @Parameter(description = "页码") int page,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页数量") int size) {
        Long userId = BaseContext.getCurrentId();
        Pageable pageable = PageRequest.of(page, size);
        return activityService.getCollectedActivities(userId,pageable);
    }

}
