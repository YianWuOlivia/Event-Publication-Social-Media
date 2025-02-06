package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.ActivityRegistration;
import com.olivia.demotest2.entity.UserBehaviorLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

                userBehaviorService.logUserInteraction(userId, activityId, "register", "Activity");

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

            userBehaviorService.logUserInteraction(userId, activityId, "register", "Activity");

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
    public String cancelRegistration(Long userId, Long registrationId) {
        // Check if the registration exists
        Optional<ActivityRegistration> optionalRegistration = registrationRepository.findByUserIdAndId(userId, registrationId);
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
            return "该活动已被创建者取消！已自动帮您取消报名！";
        }
        if (registration.getStatus() == 1) {
            // Cancel registration
            registration.setStatus(0);
            registrationRepository.save(registration);

            // Update activity's current participants
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            activityRepository.save(activity);

            // Find the interaction log by userId, contentId, and interactionType
            Optional<UserBehaviorLog> logEntry = userBehaviorLogRepository.findByUserIdAndContentIdAndInteractionTypeAndContentType(userId, activity.getId(), "register", "Activity");

            if (logEntry.isPresent()) {
                // If the log exists, modify it
                UserBehaviorLog userBehaviorLog = logEntry.get();
                userBehaviorLog.setInteractionType("cancel_registration");
                userBehaviorLogRepository.save(userBehaviorLog);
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
}

