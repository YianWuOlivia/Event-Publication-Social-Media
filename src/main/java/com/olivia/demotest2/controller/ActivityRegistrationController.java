package com.olivia.demotest2.controller;

import com.olivia.demotest2.entity.ActivityRegistration;
import com.olivia.demotest2.Service.ActivityRegistrationService;
import com.olivia.demotest2.entity.Conversation;
import com.olivia.demotest2.ws.WebSocketServer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

    /**
     * 报名活动
     * @param userId
     * @param activityId
     * @param phone
     * @param name
     * @return
     */

    // 用户报名活动 (User registers for an activity)
    @PostMapping("/register")
    @Operation(summary = "用户报名活动")
    @ApiResponses(value = {
            @ApiResponse(
            responseCode = "201",
            description = "报名成功",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = String.class, example = "报名成功！您的订单号为：123456 请妥善保管！")
            )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "报名失败，输入数据有误或活动已满",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            )})
    public ResponseEntity<String> registerActivity(@RequestParam @Parameter(description = "用户ID", example = "12345", required = true) Long userId,
                                                   @RequestParam @Parameter(description = "活动ID", example = "67890", required = true) Long activityId,
                                                   @RequestParam @Parameter(description = "用户手机号", example = "13800138000", required = true) String phone,
                                                   @RequestParam @Parameter(description = "用户姓名", example = "张三", required = true) String name) {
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
    /**
     * 取消报名
     * @param userId
     * //@param activityId
     * @return
     */
    @PostMapping("/cancel")
    @Operation(
            summary = "Cancel Registration",
            description = "Cancels a user's registration for a specific activity."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Registration cancellation was successful",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = String.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: Cancellation failed due to invalid input or other issues",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = String.class))
            )
    })
    public ResponseEntity<String> cancelRegistration(@RequestParam @Parameter(description = "ID of the user requesting the cancellation", example = "2") Long userId,
                                                     @RequestParam (required = false) @Parameter(description = "ID of the REGISTRATION to be cancelled （注意是订单ID， 不是activityID）nullable=true不必须", example = "67890") Long registrationId,
                                                     @RequestParam @Parameter(description = "ID of the activity that the user wants to cancel registration for", example = "25") Long activityId) {
        // Call the service method and get the result message
        String result = registrationService.cancelRegistration(userId, registrationId, activityId);

        // Determine response based on the result message
        if (result.equals("报名取消成功！")) {
            return ResponseEntity.ok(result); // Success
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result); // Error
        }
    }

    // 查看报名名单 (View the list of participants)
    /**
     * 查看报名名单
     * @param activityId
     * @return
     */
    @GetMapping("/participants")
    public ResponseEntity<List<ActivityRegistration>> getParticipants(@RequestParam Long activityId) {
        List<ActivityRegistration> participants = registrationService.getParticipants(activityId);
        return ResponseEntity.ok(participants);
    }

    //查看是否已报名该活动
    // Endpoint to check if the user is registered for a specific activity
    /**
     * 查看是否已报名该活动
     * @param userId
     * @param
     * @return
     */
    @GetMapping("/{activityId}/registered")
    @Operation(summary = "查看是否已报名该活动")
    @ApiResponse(responseCode = "200", description = "成功返回是否已报名", content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(type = "boolean", example = "true")))
    public ResponseEntity<Boolean> isRegistered(
            @RequestParam @Parameter(description = "用户Id", required = true) Long userId,
            @PathVariable @Parameter(description = "活动Id", required = true) Long activityId) {
        boolean isRegistered = registrationService.registered(userId, activityId);
        return ResponseEntity.ok(isRegistered);
    }
}
