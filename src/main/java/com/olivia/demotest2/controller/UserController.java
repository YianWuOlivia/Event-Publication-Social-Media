package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.UserService;
import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.User;
import io.swagger.v3.oas.annotations.Parameter;
import org.hibernate.query.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    /**
     * 获取用户资料
     * @param userId
     * @return
     */
    @GetMapping("/profile")
    public ResponseEntity<User> getProfile(@RequestParam Long userId) {
        Optional<User> optionalUser = userService.getUserProfile(userId);

        if (optionalUser.isPresent()) {
            // If the user is found, return it with HTTP 200 OK
            return ResponseEntity.ok(optionalUser.get());
        } else {
            // If the user is not found, return HTTP 404 Not Found with no body
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
        }
    }

    /**
     * 更新用户资料
     * @param userId
     * @param nickname
     * @param avatarUrl
     * @param gender
     * @param birthday
     * @param location
     * @param school
     * @param introduction
     * @param backgroundImage
     * @return
     */
    @PostMapping("/profile")
    public ResponseEntity<User> updateProfile(@RequestParam Long userId,
                                              @RequestParam(required = false) String nickname,
                                              @RequestParam(required = false) String avatarUrl,
                                              @RequestParam(required = false) String gender,
                                              @RequestParam(required = false) String birthday,
                                              @RequestParam(required = false) String location,
                                              @RequestParam(required = false) String school,
                                              @RequestParam(required = false) String introduction,
                                              @RequestParam(required = false) String backgroundImage) {

        LocalDateTime birthdayDate = null;
        if (birthday != null && !birthday.isEmpty()) {
            birthdayDate = LocalDate.parse(birthday).atStartOfDay();
        }
        User user = userService.updateUserProfile(userId, nickname, avatarUrl, gender, birthdayDate, location, school, introduction, backgroundImage);

        if (user != null) {
            // If user is found and updated, return HTTP 200 with the updated user
            return ResponseEntity.ok(user);
        } else {
            // If user is not found, return HTTP 404 Not Found
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);  // Return null body with 404 status
        }
    }

    /**
     * 获取用户基本信息
     * @param id
     * @return
     */
    @GetMapping("/{id}/basic-info")
    public ResponseEntity<?> getUserBasicInfo(@PathVariable Long id) {
        User user = userService.getUserProfile(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        return ResponseEntity.ok(user);
    }



}
