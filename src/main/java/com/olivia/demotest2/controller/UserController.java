package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.FollowService;
import com.olivia.demotest2.Service.UserService;
import com.olivia.demotest2.dto.OtherUserInfoDTO;
import com.olivia.demotest2.entity.Follow;
import com.olivia.demotest2.entity.User;
import com.olivia.demotest2.repository.ActivityRepository;
import com.olivia.demotest2.repository.PostRepository;
import com.olivia.demotest2.repository.UserBehaviorLogRepository;
import com.olivia.demotest2.repository.VideoRepository;
import com.olivia.demotest2.utils.AliOSSUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.Optional;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private FollowService followService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private VideoRepository videoRepository;
    @Autowired
    private AliOSSUtils aliOSSUtils;
    @Autowired
    private UserBehaviorLogRepository userBehaviorLogRepository;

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


    @PostMapping("/profile")
    @Operation(
            summary = "Update User Profile 更新用户资料",
            description = "Update the user profile with optional fields. Only provided fields will be updated."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully updated user profile",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input parameters"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> updateProfile(
            @Parameter(description = "User ID to update the profile", required = true, example = "1")
            @RequestParam Long userId,

            @Parameter(description = "User nickname", required = false, example = "Olivia")
            @RequestParam(required = false) String nickname,

            @Parameter(description = "Avatar image file", required = false)
            @RequestPart(required = false) MultipartFile avatar,

            @Parameter(description = "Background image file", required = false)
            @RequestPart(required = false) MultipartFile backgroundImage,

            @Parameter(description = "User gender", required = false, example = "Female")
            @RequestParam(required = false) String gender,

            @Parameter(description = "User birthday in yyyy-MM-dd format", required = false, example = "1995-08-25")
            @RequestParam(required = false) String birthday,

            @Parameter(description = "User location", required = false, example = "New York")
            @RequestParam(required = false) String location,

            @Parameter(description = "User school", required = false, example = "Harvard University")
            @RequestParam(required = false) String school,

            @Parameter(description = "User introduction", required = false, example = "Hello! I love traveling.")
            @RequestParam(required = false) String introduction
    ) {
        // 解析生日
        LocalDateTime birthdayDate = null;
        if (birthday != null && !birthday.isEmpty()) {
            try {
                birthdayDate = LocalDate.parse(birthday, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay();
            } catch (DateTimeParseException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Collections.singletonMap("error", "Invalid birthday format. Use yyyy-MM-dd"));
            }
        }

        // 处理头像和背景图片上传
        String avatarUrl = null;
        String backgroundImageUrl = null;

        try {
            if (avatar != null && !avatar.isEmpty()) {
                avatarUrl = aliOSSUtils.upload(avatar); // 上传图片到 OSS
            }
            if (backgroundImage != null && !backgroundImage.isEmpty()) {
                backgroundImageUrl = aliOSSUtils.upload(backgroundImage);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error", "File upload failed: " + e.getMessage()));
        }

        // 更新用户资料
        User user = userService.updateUserProfile(userId, nickname, avatarUrl, gender, birthdayDate, location, school, introduction, backgroundImageUrl);

        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap("error", "User not found"));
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

    /**
     * 获取对方用户信息和与用户关系
     * @param id
     * @param myId
     * @return
     */
    @GetMapping("/otherUser")
    public ResponseEntity<OtherUserInfoDTO> getOtherUserInfoWithUser(@RequestParam Long id, @RequestParam Long myId) {
        OtherUserInfoDTO dto = userService.getOtherUserInfoWithUser(id, myId);
        return ResponseEntity.ok(dto);

    }

}
