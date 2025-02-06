package com.olivia.demotest2.Service;
//
//import org.springframework.stereotype.Service;
//
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Random;
//
//@Service
//public class VerificationCodeService {
//
//    // 存储手机号和验证码的映射关系
//    private final Map<String, String> codeStore = new HashMap<>();
//
//    // 生成一个 6 位随机验证码
//    public String generateCode() {
//        Random random = new Random();
//        return String.format("%06d", random.nextInt(1000000)); // 生成6位数验证码
//    }
//
//    // 保存验证码到内存或数据库
//    public void saveCode(String phoneNumber, String code) {
//        codeStore.put(phoneNumber, code); // 这里用 HashMap 存储验证码，生产环境可以用 Redis
//    }
//
//    // 验证验证码
//    public boolean validateCode(String phoneNumber, String code) {
//        String storedCode = codeStore.get(phoneNumber);
//        return storedCode != null && storedCode.equals(code); // 判断验证码是否匹配
//    }
//}
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class VerificationCodeService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 生成并存储验证码
    public String generateAndStoreCode(String phoneNumber) {
        // 生成6位随机验证码
        String code = String.valueOf(new Random().nextInt(900000) + 100000);

        // 存储到Redis，设置过期时间（5分钟）
        String key = "sms_code:" + phoneNumber;
        redisTemplate.opsForValue().set(key, code, 5, TimeUnit.MINUTES);

        return code;
    }

    public boolean validateCode(String phoneNumber, String inputCode) {
        String key = "sms_code:" + phoneNumber;

        // 从Redis中获取验证码
        String storedCode = redisTemplate.opsForValue().get(key);

        // 判断验证码是否存在
        if (storedCode == null) {
            // 验证码不存在或已过期
            return false;
        }

        // 比较验证码
        if (storedCode.equals(inputCode)) {
            // 验证码正确，删除Redis中的验证码（防止重复验证）
            redisTemplate.delete(key);
            return true;
        }

        // 验证码不正确
        return false;
    }
}