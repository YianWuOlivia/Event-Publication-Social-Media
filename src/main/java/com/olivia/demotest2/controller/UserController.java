package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.FollowService;
import com.olivia.demotest2.Service.UserService;
import com.olivia.demotest2.entity.Follow;
import com.olivia.demotest2.entity.User;
import com.olivia.demotest2.repository.ActivityRepository;
import com.olivia.demotest2.repository.PostRepository;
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
     * @param avatar
     * @param gender
     * @param birthday
     * @param location
     * @param school
     * @param introduction
     * @param backgroundImage
     * @return
     */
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
    public ResponseEntity<User> updateProfile(
            @Parameter(description = "User ID to update the profile", required = true, example = "1") @RequestParam Long userId,
            @Parameter(description = "User nickname", required = false) @RequestPart(required = false) String nickname,
            @Parameter(description = "Avatar image file", required = false) @RequestPart(required = false) MultipartFile avatar,
            @Parameter(description = "Background image file", required = false) @RequestPart(required = false) MultipartFile backgroundImage,
            @Parameter(description = "User gender", required = false) @RequestPart(required = false) String gender,
            @Parameter(description = "User birthday in yyyy-MM-dd format", required = false) @RequestPart(required = false) String birthday,
            @Parameter(description = "User location", required = false) @RequestPart(required = false) String location,
            @Parameter(description = "User school", required = false) @RequestPart(required = false) String school,
            @Parameter(description = "User introduction", required = false) @RequestPart(required = false) String introduction) {

        // Parse the birthday if it's provided
        LocalDateTime birthdayDate = null;
        if (birthday != null && !birthday.isEmpty()) {
            birthdayDate = LocalDate.parse(birthday).atStartOfDay();
        }

        // Prepare the URLs for avatar and backgroundImage if files are provided
        String avatarUrl = null;
        String backgroundImageUrl = null;

        try {
            if (avatar != null && !avatar.isEmpty()) {
                avatarUrl = aliOSSUtils.upload(avatar); // Assuming this method generates the URL for the uploaded image
            }
            if (backgroundImage != null && !backgroundImage.isEmpty()) {
                backgroundImageUrl = aliOSSUtils.upload(backgroundImage); // Upload and generate the URL
            }
        } catch (Exception e) {
            // Handle any potential upload exceptions here
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);  // Return error response if the upload fails
        }

        // Update the user profile with the given fields
        User user = userService.updateUserProfile(userId, nickname, avatarUrl, gender, birthdayDate, location, school, introduction, backgroundImageUrl);

        if (user != null) {
            return ResponseEntity.ok(user); // Successfully updated user profile
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null); // Return 404 if the user is not found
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

//    /**
//     * 获取对方用户信息和与用户关系
//     * @param id
//     * @param myId
//     * @return
//     */
//    @GetMapping("/otherUser")
//    public ResponseEntity<?> getOtherUserInfoWithUser(@RequestParam Long id, @RequestParam Long myId) {
//        Optional<User> optionalUser = userService.getUserProfile(id);
//        Optional<Follow> my2other=followService.findfollow(id, myId);
//        Optional<Follow> other2my=followService.findfollow(myId, id);
//        if(my2other.isPresent()&&other2my.isPresent()){
//
//        }
//        if(my2other.isPresent()){
//
//        }
//        int postCount=postRepository.countPostsByUserId(id);
//        int activityCount= activityRepository.countActivitiesByCreatorId(id);
//        int videoCount=videoRepository.countVideosByUserId(id);
//
//        //假设所有都没上锁先bool isLockCollect=
//
//
//    }

}
