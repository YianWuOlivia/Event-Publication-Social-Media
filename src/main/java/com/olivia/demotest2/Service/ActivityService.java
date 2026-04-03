package com.olivia.demotest2.Service;

import com.olivia.demotest2.common.BaseContext;
import com.olivia.demotest2.entity.*;
import com.olivia.demotest2.repository.*;
import com.olivia.demotest2.response.InteractMessage;
import com.olivia.demotest2.response.SystemMessage;
import com.olivia.demotest2.utils.AliOSSUtils;
import com.olivia.demotest2.dto.ActivityDetailsDTO;
import com.olivia.demotest2.utils.GaodeMapUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static com.olivia.demotest2.ws.WebSocketServer.sendInteractMessage;
import static com.olivia.demotest2.ws.WebSocketServer.sendSyetemMessage;

@Service
public class ActivityService {

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private AliOSSUtils aliOSSUtils;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityRegistrationRepository activityRegistrationRepository;

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Autowired
    private UserBehaviorLogRepository userBehaviorLogRepository;

    @Autowired
    private GroupChatRepository groupChatRepository;

    @Autowired
    private GroupMemberService groupMemberService;

    @Autowired
    private UserService userService;

    @Autowired
    private GaodeMapUtil gaodeMapUtil;


    // 发布新活动
    public Activity createActivity(Activity activity, List<MultipartFile> files) throws IOException {
        activity.setCreatedTime(LocalDateTime.now());
        activity.setUpdatedTime(LocalDateTime.now());

        // 调用 GaodeMapUtil 获取经纬度
        if (activity.getLocation() != null && !activity.getLocation().isEmpty() && !activity.getLocation().equals("线上")) {
            String location = gaodeMapUtil.getCoordinatesFromAddress(activity.getLocation());
            if (location != null) {
                String[] coords = location.split(",");
                activity.setLongitude(Double.parseDouble(coords[0])); // 经度
                activity.setLatitude(Double.parseDouble(coords[1]));  // 纬度
            } else {
                return null;
            }
        }

        if (files != null && !files.isEmpty()) {
            List<String> imageUrls = new ArrayList<>();
            for (int i = 0; i < Math.min(files.size(), 9); i++) {
                String url = aliOSSUtils.upload(files.get(i));
                imageUrls.add(url);
            }
            activity.setImages(imageUrls);  // Set the list of image URLs
        }

        activityRepository.save(activity);

        // 创建群聊
        GroupChat groupChat = new GroupChat();
        groupChat.setActivityId(activity.getId());
        groupChat.setOwnerId(activity.getCreatorId());
        groupChat.setGroupName(activity.getTitle()+"群");
        groupChat.setGroupDescription("This is the group chat for: " + activity.getTitle());
        if (activity.getImages()!=null && activity.getImages().size()>0) {
            groupChat.setGroupAvatar(activity.getImages().get(0));
        } else {
            groupChat.setGroupAvatar("insert-link-to-default-group-avatar");
        }
        groupChatRepository.save(groupChat);

        //群主入群
        GroupMember groupMember = new GroupMember();
        groupMember.setGroupChat(groupChat);
        groupMember.setUserId(activity.getCreatorId());
        groupMember.setRole("OWNER");
        groupMember.setJoinedTime(LocalDateTime.now());
        groupMember.setNickname(groupChat.getGroupName());
        groupMember.setAvatar(groupChat.getGroupAvatar());
        groupMemberService.save(groupMember);

        return activity;
    }

    // 修改活动
    public Activity updateActivity(Long id, Activity updatedActivity, List<MultipartFile> files) throws IOException {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        activity.setTitle(updatedActivity.getTitle());
        activity.setDescription(updatedActivity.getDescription());
        activity.setStartTime(updatedActivity.getStartTime());
        activity.setEndTime(updatedActivity.getEndTime());
        activity.setLocation(updatedActivity.getLocation());
        activity.setMaxParticipants(updatedActivity.getMaxParticipants());
        activity.setUpdatedTime(LocalDateTime.now());
        if (files != null && !files.isEmpty()) {
            List<String> imageUrls = new ArrayList<>();
            for (int i = 0; i < Math.min(files.size(), 9); i++) {
                String url = aliOSSUtils.upload(files.get(i));
                imageUrls.add(url);
            }
            activity.setImages(imageUrls);  // Update the image list
        }
        return activityRepository.save(activity);
    }

    // 删除活动
    // 删除活动 (Delete an activity)
    @Transactional
    public String deleteActivity(Long activityId, Long userId) {
        // Check if the activity exists
        Optional<Activity> optionalActivity = activityRepository.findById(activityId);
        if (optionalActivity.isEmpty()) {
            return "活动不存在"; // Error message if activity is not found
        }

        Activity activity = optionalActivity.get();

        // Check if the user is the creator of the activity
        if (!activity.getCreatorId().equals(userId)) {
            return "您无权取消此活动"; // Error message if user is not the creator
        }

        // Mark the activity as cancelled by the creator
        activity.setStatus("cancelled_by_creator");
        activityRepository.save(activity);

        // Notify registered users or perform other related actions
        handleActivityCancellationForRegistrations(activityId);

        // 获取群聊信息
        GroupChat groupChat = groupChatRepository.findByActivityId(activityId);
        if (groupChat != null) {
            // 先删除所有群成员
            groupMemberService.deleteByGroupChat(groupChat);
            // 再删除群聊
            groupChatRepository.delete(groupChat);
        }

        SystemMessage systemMessage = new SystemMessage();
        systemMessage.setName(activity.getTitle());
        systemMessage.setImageUrl(activity.getImages().get(0));
        systemMessage.setContent("活动已被取消");
        //查找所有群成员
        assert groupChat != null;
        List<Long> memberIds = groupMemberService.getGroupMemberIds(groupChat.getId());
        //推送消息
        CompletableFuture.runAsync(()->{
            for (Long memberId : memberIds) {
                Optional<User> optionalUser = userRepository.findById(memberId);
                if (optionalUser.isPresent()) {
                    User user = optionalUser.get();
                    sendSyetemMessage(user.getId(), systemMessage);
                }
            }
        });

        return "活动已成功取消"; // Success message
    }

    // Get all activities that I created
    public Page<Activity> getActivitiesByCreator(Long userId, Pageable pageable) {
        return activityRepository.findAllByCreatorId(userId,pageable);
    }

    //Method to search activities based on various optional filters
    public List<Activity> getActivities(String keyword, String category, LocalDateTime startTime, LocalDateTime endTime) {
        // Ensure that at least one filter is provided
        if (keyword == null && category == null && startTime == null && endTime == null) {
            throw new IllegalArgumentException("At least one filter must be provided.");
        }

        // Call the repository method that builds the query based on the provided filters
        return activityRepository.getActivities(keyword, category, startTime, endTime);
    }

//    public List<Activity> getActivities(String keyword, String category, LocalDateTime startTime, Integer free, Integer available) {
//        // Ensure that at least one filter is provided
//        if (keyword == null && category == null && startTime == null && ) {
//            throw new IllegalArgumentException("At least one filter must be provided.");
//        }
//
//        // Call the repository method that builds the query based on the provided filters
//        return activityRepository.getActivities(keyword, category, startTime, endTime);
//    }

    // 查询活动详情
    public ActivityDetailsDTO getActivityDetails(Long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));

        User creator = userRepository.findById(activity.getCreatorId())
                .orElseThrow(() -> new RuntimeException("活动的创建者不存在"));

        int remainingspot = activity.getMaxParticipants() - activity.getCurrentParticipants();

        // Fetch the 3 most recent users who registered for the activity
        List<User> recentRegistrants = activityRegistrationRepository.findTop3ByActivityIdOrderByRegistrationTimeDesc(id)
                .stream()
                .map(registration -> userRepository.findById(registration.getUserId())
                        .orElseThrow(() -> new RuntimeException("注册用户不存在")))
                .collect(Collectors.toList());

        return new ActivityDetailsDTO(activity, creator, remainingspot, recentRegistrants);
    }

    // Method to collect an activity收藏活动
    public String collectActivity(Long userId, Long activityId) {
        // Find the activity by its ID
        Optional<Activity> optionalActivity = activityRepository.findById(activityId);

        // Check if the activity exists
        if (optionalActivity.isPresent()) {
            Activity activity = optionalActivity.get();
            if (activity.getStatus().equals("cancelled_by_creator")) {
                return "此活动已被创建者取消！";
            }else {
                // Check if the user has already collected this activity
                boolean isAlreadyCollected = userBehaviorService.isActivityBehaviorExist(userId, activityId, "collect");

                if (isAlreadyCollected) {
                    return "你已经收藏过这个活动！";  // Prevent duplicate collection
                }
                userBehaviorService.logUserInteraction(userId, activityId, "collect", "Activity");
                // Increment the collects field
                activity.setCollects(activity.getCollects() + 1);
                // Save the updated post back to the database
                activityRepository.save(activity);

                //推送互动消息给活动发起人
                InteractMessage interactMessage = new InteractMessage();
                User user = userService.getUserById(userId).get();
                interactMessage.setName(user.getNickname());
                interactMessage.setImageUrl(user.getAvatarUrl());
                interactMessage.setContent("收藏了你发布的"+activity.getTitle()+"活动");
                sendInteractMessage(activity.getCreatorId(),interactMessage);

                return "活动收藏成功！";
            }
        } else {
            return "此活动不存在！";
        }
    }

    //Method to cancel a collect取消收藏活动
    public String undoCollectActivity(Long userId, Long activityId) {
        // Find the activity by its ID
        Optional<Activity> optionalActivity = activityRepository.findById(activityId);

        // Check if the activity exists
        if (optionalActivity.isPresent()) {
            Activity activity = optionalActivity.get();
            if (activity.getStatus().equals("cancelled_by_creator")) {
                return "此活动已被创建者取消!";
            } else {
                // Attempt to delete the original collect log entry
                boolean deleted = userBehaviorService.deleteUserInteraction(userId, activityId, "collect", "Activity");

                if (!deleted) {
                    return "您尚未收藏此活动，无法取消收藏！";
                }

                // Check if the collects field is greater than 0 to avoid negative values
                if (activity.getCollects() > 0) {
                    // Decrement the collects field
                    activity.setCollects(activity.getCollects() - 1);
                    // Save the updated activity back to the database
                    activityRepository.save(activity);

                    //推送互动消息给活动发起人
                    InteractMessage interactMessage = new InteractMessage();
                    User user = userService.getUserById(userId).get();
                    interactMessage.setName(user.getNickname());
                    interactMessage.setImageUrl(user.getAvatarUrl());
                    interactMessage.setContent("取消收藏了你发布的"+activity.getTitle()+"活动");
                    sendInteractMessage(activity.getCreatorId(),interactMessage);

                    return "活动取消收藏成功！";
                } else {
                    return "此活动当前没有收藏！";
                }
            }
        } else {
            return "此活动不存在！";
        }
    }

    // Method to get all activities collected by a user获取用户收藏的所有活动
    public List<Long> getAllCollectedActivities(Long userId) {
        // Fetch the list of activity IDs
        List<Long> collectedActivityIds = userBehaviorLogRepository.findByUserIdAndInteractionTypeAndContentType(userId, "collect", "Activity");
        return collectedActivityIds;
    }

    // Method to get all activities interacted by a user
    public Page<Long> getInteractedActivities(Long userId, String type, Pageable pageable) {
        if (type.equals("all")) {
            // Fetch the list of activity IDs with pagination
            return userBehaviorLogRepository.findDistinctContentIdsByUserIdAndContentType2(userId, "Activity", pageable);
        } else {
            // Fetch the list of activity IDs filtered by interaction type with pagination
            return userBehaviorLogRepository.findByUserIdAndInteractionTypeAndContentType2(userId, type, "Activity", pageable);
        }
    }

    public Activity getActivityById(Long id) {
        return activityRepository.findById(id).orElseThrow(() -> new RuntimeException("Post not found"));
    }
    public void incrementViews(Long activityId) {
        Activity activity = getActivityById(activityId);
        activity.setViews(activity.getViews() + 1);
        activityRepository.save(activity);
    }

    public void incrementLikes(Long activityId) {
        Activity activity = getActivityById(activityId);
        activity.setViews(activity.getLikes() + 1);
        activityRepository.save(activity);

        //推送互动消息给活动发起人
        InteractMessage interactMessage = new InteractMessage();
        User user = userService.getUserById(BaseContext.getCurrentId()).get();
        interactMessage.setName(user.getNickname());
        interactMessage.setImageUrl(user.getAvatarUrl());
        interactMessage.setContent("点赞了你发布的"+activity.getTitle()+"活动");
        sendInteractMessage(activity.getCreatorId(),interactMessage);
    }

//    public List<Activity> filterEvents(String bigCategory, String category, String city, LocalDate startDate, LocalDate endDate,
//                                    Boolean isFree, Boolean isFull, Double latitude, Double longitude, Double distance) {
//        LocalDateTime startDateTime = (startDate != null) ? startDate.atStartOfDay() : null;
//        LocalDateTime endDateTime = (endDate != null) ? endDate.atTime(LocalTime.MAX) : null;
//        if (category == null || category.isEmpty() || category.equals("全部")) {
//            return activityRepository.filterActivityByBigCategory(bigCategory, city, startDateTime, endDateTime, isFree, isFull, latitude, longitude, distance);
//        } else {
//            return activityRepository.filterEvents(category, city, startDateTime, endDateTime, isFree, isFull, latitude, longitude, distance);
//        }
//    }

    public List<ActivityDetailsDTO> filterEvents(String bigCategory, String category, String city, LocalDate startDate, LocalDate endDate,
                                       Boolean isFree, Boolean isFull, Boolean distance, Double latitude, Double longitude) {
        LocalDateTime startDateTime = (startDate != null) ? startDate.atStartOfDay() : null;
        LocalDateTime endDateTime = (endDate != null) ? endDate.atTime(LocalTime.MAX) : null;
        if (category == null || category.isEmpty() || category.equals("全部")) {
            List<ActivityDetailsDTO> activities = activityRepository.filterActivityByBigCategory(bigCategory, city, startDateTime, endDateTime, isFree, isFull, distance, latitude, longitude);
            for (ActivityDetailsDTO activity : activities) {
                User creator = userRepository.findById(activity.getActivity().getCreatorId())
                        .orElseThrow(() -> new RuntimeException("活动的创建者不存在"));
                // Fetch the 3 most recent users who registered for the activity
                List<User> recentRegistrants = activityRegistrationRepository.findTop3ByActivityIdOrderByRegistrationTimeDesc(activity.getActivity().getId())
                        .stream()
                        .map(registration -> userRepository.findById(registration.getUserId())
                                .orElseThrow(() -> new RuntimeException("注册用户不存在")))
                        .collect(Collectors.toList());
                activity.setCreator(creator);
                activity.setRecentRegistrants(recentRegistrants);
            }
            return activities;
        } else {
            List<ActivityDetailsDTO> activities = activityRepository.filterEvents(category, city, startDateTime, endDateTime, isFree, isFull, distance, latitude, longitude);
            for (ActivityDetailsDTO activity : activities) {
                User creator = userRepository.findById(activity.getActivity().getCreatorId())
                        .orElseThrow(() -> new RuntimeException("活动的创建者不存在"));
                // Fetch the 3 most recent users who registered for the activity
                List<User> recentRegistrants = activityRegistrationRepository.findTop3ByActivityIdOrderByRegistrationTimeDesc(activity.getActivity().getId())
                        .stream()
                        .map(registration -> userRepository.findById(registration.getUserId())
                                .orElseThrow(() -> new RuntimeException("注册用户不存在")))
                        .collect(Collectors.toList());
                activity.setCreator(creator);
                activity.setRecentRegistrants(recentRegistrants);
            }
            return activities;
        }
    }

    private void handleActivityCancellationForRegistrations(Long activityId) {
        List<ActivityRegistration> registrations = activityRegistrationRepository.findByActivityIdAndStatus(activityId, 1);

        for (ActivityRegistration registration : registrations) {// Only update active registrations
            registration.setStatus(2); // Status 2: "Cancelled by creator"
            activityRegistrationRepository.save(registration);
        }

        // Delete all associated "collect," "like," and "view" entries in UserBehaviorLog for "Activity"
        List<String> interactionTypes = List.of("collect", "like", "view");
        for (String interactionType : interactionTypes) {
            userBehaviorLogRepository.deleteByContentIdAndInteractionTypeAndContentType(activityId, interactionType, "Activity");
        }
    }

    public ResponseEntity<Page<Activity>> getCollectedActivities(Long userId, Pageable pageable) {
        List<UserBehaviorLog> type = userBehaviorLogRepository.findByUserIdAndInteractionTypeAndContentType(userId, "collect", "Activity", pageable);
        return ResponseEntity.ok(new PageImpl<>(type.stream()
                .map(log -> activityRepository.findById(log.getContentId()).orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList()), pageable, type.size()));
    }
}

