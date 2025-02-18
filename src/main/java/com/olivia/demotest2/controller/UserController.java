package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.UserService;
import com.olivia.demotest2.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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

        // If the user is found, return it with HTTP 200 OK
        // If the user is not found, return HTTP 404 Not Found with no body
        return optionalUser.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(null));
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

    /**
     * 根据用户名模糊查询或者根据用户ID唯一查询
     * @param username
     * @param page
     * @param size
     * @return
     */
    @GetMapping("/search/user")
    @Operation(summary = "根据用户名模糊查询或账户ID唯一匹配")
    @ApiResponse(
            responseCode = "200",
            description = "查询成功",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Page.class)
            )
    )
    public ResponseEntity<Page<User>> searchUsers(@RequestParam(required = false) @Parameter(description = "用户名") String username,
                                                  @RequestParam(required = false) @Parameter(description = "用户唯一ID")String userId,
                                                  @RequestParam(defaultValue = "0") @Parameter(description = "页码") int page,
                                                  @RequestParam(defaultValue = "10") @Parameter(description = "每页数量") int size) {
        if(userId == null && username == null){
            throw new RuntimeException("请输入用户名或账号");
        }
        Page<User> users = userService.searchUsers(username,userId, page, size);
        return ResponseEntity.ok(users);
    }



}
