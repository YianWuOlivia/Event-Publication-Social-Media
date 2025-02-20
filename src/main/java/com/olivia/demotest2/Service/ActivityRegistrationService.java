package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.*;
import com.olivia.demotest2.repository.*;
import com.olivia.demotest2.response.SystemMessage;
import com.olivia.demotest2.ws.WebSocketServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static com.olivia.demotest2.ws.WebSocketServer.sendSyetemMessage;
import static com.olivia.demotest2.ws.WebSocketServer.webSocketMap;

@Service
public class ActivityRegistrationService {

    @Autowired
    private ActivityRegistrationRepository registrationRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Autowired
    private UserBehaviorLogRepository userBehaviorLogRepository;

    @Autowired
    private GroupChatRepository groupChatRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    @Autowired
    private UserService userService;

    // 用户报名活动
    public String registerActivity(Long userId, Long activityId, String phone, String name) {
        Activity activity = activityRepository.findById(activityId)
                .orElse(null);
        if (activity == null) {
            return "活动不存在"; // Return error message if activity is not found
        }
        if(activity.getStatus().equals("cancelled_by_creator")){
            return "该活动已被创建者取消！";
        }
        if(activity.getCurrentParticipants() >= activity.getMaxParticipants()){
            return "该活动已满员，无法添加报名！";
        }
        // Check if there is already a registration entry for the user and activity
        Optional<ActivityRegistration> existingRegistration = registrationRepository.findByUserIdAndActivityIdAndNameAndPhone(userId, activityId, name, phone);
        if (existingRegistration.isPresent()) {
            ActivityRegistration registration = existingRegistration.get();
            if (registration.getStatus() == 1) {
                return "用户已报名该活动！"; // Return error message for already registered
            } else {
                // Update the status to 1 (registered)
                registration.setStatus(1);
                registration.setRegistrationTime(LocalDateTime.now()); // Update timestamp
                registrationRepository.save(registration);

                activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
                activityRepository.save(activity);

                // 加入群聊
                GroupChat groupChat = groupChatRepository.findByActivityId(activityId);
                if (groupChat != null) {
                    GroupMember member = new GroupMember();
                    member.setUserId(userId);
                    member.setGroupChat(groupChat);
                    member.setRole("MEMBER");
                    member.setJoinedTime(LocalDateTime.now());
                    member.setNickname(groupChat.getGroupName());
                    member.setAvatar(groupChat.getGroupAvatar());
                    groupMemberRepository.save(member);
                }

                userBehaviorService.logUserInteraction(userId, activityId, "register", "Activity");

                //推送消息给用户本人
                SystemMessage systemMessage = new SystemMessage();
                systemMessage.setName(activity.getTitle());
                systemMessage.setImageUrl(activity.getImages().get(0));
                systemMessage.setContent("您已成功报名"+activity.getTitle());
                sendSyetemMessage(userId,systemMessage);

                //推送消息给活动发起人
                SystemMessage systemMessage1 = new SystemMessage();
                User user = userService.getUserById(userId).get();
                systemMessage1.setName(user.getNickname());
                systemMessage1.setImageUrl(user.getAvatarUrl());
                systemMessage1.setContent("报名了您发布的"+activity.getTitle()+"活动");
                sendSyetemMessage(activity.getCreatorId(),systemMessage1);

                return "报名成功！您的订单号为：" + registration.getId() + " 请妥善保管！"; // Return success message for re-registration
            }
        } else {
            // No existing registration; create a new one
            ActivityRegistration registration = new ActivityRegistration();
            registration.setUserId(userId);
            registration.setActivityId(activityId);
            registration.setRegistrationTime(LocalDateTime.now());
            registration.setStatus(1); // Set status to "Registered"
            registration.setPhone(phone);
            registration.setName(name);
            registrationRepository.save(registration);

            activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
            activityRepository.save(activity);

            // 加入群聊
            GroupChat groupChat = groupChatRepository.findByActivityId(activityId);
            if (groupChat != null) {
                GroupMember member = new GroupMember();
                member.setUserId(userId);
                member.setGroupChat(groupChat);
                groupMemberRepository.save(member);
            }
            Optional<UserBehaviorLog> logEntry = userBehaviorLogRepository.findByUserIdAndContentIdAndInteractionTypeAndContentType(userId, activity.getId(), "cancel_registration", "Activity");

            if (logEntry.isPresent()) {
                // If the log exists, delete it
                boolean deleted = userBehaviorService.deleteUserInteraction(userId, activity.getId(), "cancel_registration", "Activity");
            }
            userBehaviorService.logUserInteraction(userId, activityId, "register", "Activity");

            //推送消息给用户本人
            SystemMessage systemMessage = new SystemMessage();
            systemMessage.setName(activity.getTitle());
            systemMessage.setImageUrl(activity.getImages().get(0));
            systemMessage.setContent("您已成功报名"+activity.getTitle());
            sendSyetemMessage(userId,systemMessage);

            //推送消息给活动发起人
            SystemMessage systemMessage1 = new SystemMessage();
            User user = userService.getUserById(userId).get();
            systemMessage1.setName(user.getNickname());
            systemMessage1.setImageUrl(user.getAvatarUrl());
            systemMessage1.setContent("报名了您发布的"+activity.getTitle()+"活动");
            sendSyetemMessage(activity.getCreatorId(),systemMessage1);

            return "报名成功！您的订单号为：" + registration.getId() + " 请妥善保管！"; // Return success message for new registration
        }
    }


//    public void registerActivity(Long userId, Long activityId) {
//        Activity activity = activityRepository.findById(activityId)
//                .orElseThrow(() -> new RuntimeException("活动不存在"));
//        // Check if there is already a registration entry for the user and activity
//        Optional<ActivityRegistration> existingRegistration = registrationRepository.findByUserIdAndActivityId(userId, activityId);
//
//        if (existingRegistration.isPresent()) {
//            ActivityRegistration registration = existingRegistration.get();
//            if (registration.getStatus() == 1) {
//                throw new RuntimeException("用户已报名该活动！");
//            } else {
//                // Update the status to 1 (registered)
//                registration.setStatus(1);
//                registration.setRegistrationTime(LocalDateTime.now()); // Update timestamp
//                registrationRepository.save(registration);
//
//                activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
//                activityRepository.save(activity);
//            }
//        } else {
//            // No existing registration; create a new one
//            ActivityRegistration registration = new ActivityRegistration();
//            registration.setUserId(userId);
//            registration.setActivityId(activityId);
//            registration.setRegistrationTime(LocalDateTime.now());
//            registration.setStatus(1); // Set status to "Registered"
//            registrationRepository.save(registration);
//
//            activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
//            activityRepository.save(activity);
//        }
//    }
//    public void registerActivity(Long userId, Long activityId) {
//        Activity activity = activityRepository.findById(activityId)
//                .orElseThrow(() -> new RuntimeException("活动不存在"));
//
//        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
//            throw new RuntimeException("报名人数已满");
//        }
//
//        ActivityRegistration registration = new ActivityRegistration();
//        registration.setUserId(userId);
//        registration.setActivityId(activityId);
//        registration.setRegistrationTime(LocalDateTime.now());
//        registration.setStatus(1);
//        registrationRepository.save(registration);
//
//        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
//        activityRepository.save(activity);
//    }

    // 用户取消报名
    public String cancelRegistration(Long userId, Long registrationId, Long activityId) {
        // Check if the registration exists
        Optional<ActivityRegistration> optionalRegistration;
        if(registrationId != null) {
            optionalRegistration = registrationRepository.findByUserIdAndId(userId, registrationId);
        } else {
            optionalRegistration = registrationRepository.findByUserIdAndActivityId(userId, activityId);
        }
        if (optionalRegistration.isEmpty()) {
            return "报名记录不存在"; // Error message if no registration is found
        }

        ActivityRegistration registration = optionalRegistration.get();

        // Check if the activity exists
        Optional<Activity> optionalActivity = activityRepository.findById(registration.getActivityId());
        if (optionalActivity.isEmpty()) {
            return "活动不存在"; // Error message if no activity is found
        }
        Activity activity = optionalActivity.get();

        if(activity.getStatus().equals("cancelled_by_creator")){
            // 退出群聊
            GroupChat groupChat = groupChatRepository.findByActivityId(activity.getId());
            if (groupChat != null) {
                groupMemberRepository.deleteByUserIdAndGroupChat(userId, groupChat);
            }
            return "该活动已被创建者取消！已自动帮您取消报名！";
        }
        if (registration.getStatus() == 1) {
            // Cancel registration
            registration.setStatus(0);
            registrationRepository.save(registration);

            // Update activity's current participants
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            activityRepository.save(activity);

            // 退出群聊
            GroupChat groupChat = groupChatRepository.findByActivityId(activity.getId());
            if (groupChat != null) {
                groupMemberRepository.deleteByUserIdAndGroupChat(userId, groupChat);
            }

            //推送消息给用户本人
            SystemMessage systemMessage = new SystemMessage();
            systemMessage.setName(activity.getTitle());
            systemMessage.setImageUrl(activity.getImages().get(0));
            systemMessage.setContent("您已取消参加"+activity.getTitle());
            sendSyetemMessage(userId,systemMessage);

            //推送消息给活动发起人
            SystemMessage systemMessage2 = new SystemMessage();
            User user = userService.getUserById(userId).get();
            systemMessage2.setName(user.getNickname());
            systemMessage2.setImageUrl(user.getAvatarUrl());
            systemMessage2.setContent("取消报名你发布的"+activity.getTitle()+"活动");
            sendSyetemMessage(activity.getCreatorId(),systemMessage2);

            // Find the interaction log by userId, contentId, and interactionType
            Optional<UserBehaviorLog> logEntry = userBehaviorLogRepository.findByUserIdAndContentIdAndInteractionTypeAndContentType(userId, activity.getId(), "register", "Activity");

            if (logEntry.isPresent()) {
                // If the log exists, modify it
                UserBehaviorLog userBehaviorLog = logEntry.get();
                userBehaviorLog.setInteractionType("cancel_registration");
                userBehaviorLogRepository.save(userBehaviorLog);
                boolean deleted = userBehaviorService.deleteUserInteraction(userId, activity.getId(), "register", "Activity");
                return "报名取消成功！"; // Success message
            } else {
                // Log entry does not exist
                return "用户互动记录中未查找到报名记录！";
            }

        } else {
            return "此活动报名已被取消！"; // Error message for already canceled
        }
    }
//    public void cancelRegistration(Long userId, Long activityId) {
//        ActivityRegistration registration = registrationRepository.findByUserIdAndActivityId(userId, activityId)
//                .orElseThrow(() -> new RuntimeException("报名记录不存在"));
//
//        Activity activity = activityRepository.findById(activityId)
//                .orElseThrow(() -> new RuntimeException("活动不存在"));
//
//        if(registration.getStatus() == 1) {
//            registration.setStatus(0);
//            registrationRepository.save(registration);
//            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
//            activityRepository.save(activity);
//        }else{
//            throw new RuntimeException("此活动报名已被取消！");
//        }
//    }

    // 查看报名名单
    public List<ActivityRegistration> getParticipants(Long activityId) {
        return registrationRepository.findByActivityIdAndStatus(activityId, 1);
    }

    //查看是否已报名该活动
    public boolean registered(Long userId, Long activityId) {
        Optional<ActivityRegistration> registrationstatus = registrationRepository.findByUserIdAndActivityId(userId, activityId);
        if (registrationstatus.isPresent()) {
            ActivityRegistration registration = registrationstatus.get();
            if (registration.getStatus() == 1) {
                return true;
            }
        }
        return false;
    }

    public boolean activityRelation(Long userId, Long targetId) {
        // 查询 targetId 发布的活动
        List<Activity> targetActivities = activityRepository.findByCreatorId(targetId);

        // 检查 userId 是否报名了 targetId 发布的活动
        for (Activity activity : targetActivities) {
            Optional<ActivityRegistration> registration = registrationRepository.findByUserIdAndActivityId(userId, activity.getId());
            if (registration.isPresent() && registration.get().getStatus() == 1) {
                return true;  // 如果找到了报名记录且状态为已报名，直接返回true
            }
        }

        // 如果没有找到，查询 userId 发布的活动
        List<Activity> userActivities = activityRepository.findByCreatorId(userId);

        // 检查 targetId 是否报名了 userId 发布的活动
        for (Activity activity : userActivities) {
            Optional<ActivityRegistration> registration = registrationRepository.findByUserIdAndActivityId(targetId, activity.getId());
            if (registration.isPresent() && registration.get().getStatus() == 1) {
                return true;  // 如果找到了报名记录且状态为已报名，返回true
            }
        }

        // 如果两个查询都没有结果，返回false
        return false;
    }
}

