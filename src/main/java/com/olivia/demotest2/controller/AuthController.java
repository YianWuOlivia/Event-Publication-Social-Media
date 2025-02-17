package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.SmsService;
import com.olivia.demotest2.repository.UserRepository;
import com.olivia.demotest2.Service.UserService;
import com.olivia.demotest2.Service.VerificationCodeService;
import com.olivia.demotest2.entity.User;
import com.olivia.demotest2.utils.JwtTokenProvider;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private SmsService smsService;

    @Autowired
    private VerificationCodeService verificationCodeService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final long SMS_COOLDOWN_TIME = 60; // 1 minute cooldown in seconds
    private static final String SMS_PREFIX = "sms:cooldown:"; // Prefix for SMS rate-limiting keys


    // 生成验证码接口
    /**
     * 生成验证码
     * @param phoneNumber
     * @return
     */
    @PostMapping("/sendCode")
    public Map<String, String> sendCode(@RequestParam String phoneNumber) {
        Map<String, String> response = new HashMap<>();

        // Redis key for this phone number's rate-limiting
        String redisKey = SMS_PREFIX + phoneNumber;

        // Check if the phone number is in the cooldown period
        ValueOperations<String, String> valueOps = redisTemplate.opsForValue();
        String lastSentTime = valueOps.get(redisKey);

        if (lastSentTime != null) {
            // If an SMS was sent within the last 1 minute, block the request
            response.put("message", "请稍后再试，验证码发送频率过高");
            return response;
        }
        // 1. Generate and store the verification code
        String code = verificationCodeService.generateAndStoreCode(phoneNumber);

        // 2. Send the verification code via SMS
        boolean isSmsSent = smsService.sendSms(phoneNumber, code);  // Use SmsService to send the SMS

        if (isSmsSent) {
            // Store the current time as the last SMS sent time in Redis
            valueOps.set(redisKey, "sent", SMS_COOLDOWN_TIME, TimeUnit.SECONDS); // Set the expiration to 60 seconds
            response.put("message", "验证码已发送");
        } else {
            response.put("message", "短信发送失败，请稍后再试");
        }
        return response;
    }

    @Autowired
    private UserService userService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * 注册接口
     * @param phoneNumber
     * @param password
     * @return
     */
    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestParam String phoneNumber, @RequestParam String password) {
        User user = userService.register(phoneNumber, password);
        return ResponseEntity.ok(user);
    }

    /**
     * 登录接口
     * @param phoneNumber
     * @param password
     * @param session
     * @return
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestParam String phoneNumber, @RequestParam String password, HttpSession session) {
        Optional<User> optionalUser = userService.login(phoneNumber, password);

        if (optionalUser.isPresent()) {
            // Successful login: generate JWT and return user + token
            User user = optionalUser.get();
            String jwt = jwtTokenProvider.createToken(user);

            Map<String, Object> response = new HashMap<>();
            response.put("token", jwt);
            response.put("user", user);

            session.setAttribute("userId", user.getId());
            return ResponseEntity.ok(response);  // Return HTTP 200 with user and token
        } else {
            // Unsuccessful login: return an error response
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Invalid phone number or password.");

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);  // Return HTTP 401 with error message
        }
    }


    /**
     * 验证验证码接口
     * @param phoneNumber
     * @param code
     * @return
     */
    @PostMapping("/verifyCode")
    public ResponseEntity<Map<String, Object>> verifyCode(@RequestParam String phoneNumber, @RequestParam String code) {
        boolean isValid = verificationCodeService.validateCode(phoneNumber, code);

        Map<String, Object> response = new HashMap<>();

        if (isValid) {
            // If the code is valid, proceed to find or create the user
            Optional<User> user = userRepository.findByPhoneNumber(phoneNumber);
            if (user.isPresent()) {
                // Code is valid & User is found, generate a JWT token
                String token = jwtTokenProvider.createToken(user.orElse(null));

                response.put("message", "验证码校验成功");
                response.put("user", user);
                response.put("token", token);  // Return the token in the response

                // Return HTTP 200 OK with the response body
                return ResponseEntity.ok(response);

                //MAYBE: return ResponseEntity.ok(user) like login method's return type
            }else{
                response.put("message", "此手机号还未绑定账号，请先注册新账号！");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } else {
            // Code is invalid or expired
            response.put("message", "验证码错误或已过期");

            // Return HTTP 400 Bad Request for invalid code
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
}
