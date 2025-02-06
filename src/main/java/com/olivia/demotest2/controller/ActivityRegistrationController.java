package com.olivia.demotest2.controller;

import com.olivia.demotest2.entity.ActivityRegistration;
import com.olivia.demotest2.Service.ActivityRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/registrations")
public class ActivityRegistrationController {

    @Autowired
    private ActivityRegistrationService registrationService;

    // 用户报名活动 (User registers for an activity)
    @PostMapping("/register")
    public ResponseEntity<String> registerActivity(@RequestParam Long userId,
                                                   @RequestParam Long activityId,
                                                   @RequestParam String phone,
                                                   @RequestParam String name) {
        // Call the service method and get the result string
        String result = registrationService.registerActivity(userId, activityId, phone , name);

        // Determine response based on the result message
        if (result.contains("成功")) {
            return ResponseEntity.status(HttpStatus.CREATED).body(result); // Success
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result); // Error
        }
    }

    // 用户取消报名 (User cancels registration)
    @PostMapping("/cancel")
    public ResponseEntity<String> cancelRegistration(@RequestParam Long userId, @RequestParam Long activityId) {
        // Call the service method and get the result message
        String result = registrationService.cancelRegistration(userId, activityId);

        // Determine response based on the result message
        if (result.equals("报名取消成功！")) {
            return ResponseEntity.ok(result); // Success
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result); // Error
        }
    }

    // 查看报名名单 (View the list of participants)
    @GetMapping("/participants")
    public ResponseEntity<List<ActivityRegistration>> getParticipants(@RequestParam Long activityId) {
        List<ActivityRegistration> participants = registrationService.getParticipants(activityId);
        return ResponseEntity.ok(participants);
    }

    //查看是否已报名该活动
    // Endpoint to check if the user is registered for a specific activity
    @GetMapping("/{activityId}/registered")
    public ResponseEntity<Boolean> isRegistered(
            @RequestParam Long userId,
            @PathVariable Long activityId) {
        boolean isRegistered = registrationService.registered(userId, activityId);
        return ResponseEntity.ok(isRegistered);
    }
}
