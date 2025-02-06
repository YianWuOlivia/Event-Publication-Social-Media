package com.olivia.demotest2.Service;

import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.profile.DefaultProfile;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SmsService {

    // Aliyun API credentials and configurations
    private static final String ACCESS_KEY_ID = "LTAI5tQSMqTQvYD58Tw9z7UU";
    private static final String ACCESS_KEY_SECRET = "f2HhbfR00LK3aGHZ92YNaHr2OJe5WE";
    private static final String SIGN_NAME = "阿里云短信测试"; // Your Aliyun SMS SignName
    private static final String TEMPLATE_CODE = "SMS_154950909"; // Your Template Code

    // Method to send the SMS
    public boolean sendSms(String phoneNumber, String code) {
        // Initialize Aliyun SMS client
        DefaultProfile profile = DefaultProfile.getProfile("default", ACCESS_KEY_ID, ACCESS_KEY_SECRET);
        IAcsClient client = new DefaultAcsClient(profile);

        // Create the request
        CommonRequest request = new CommonRequest();
        request.setMethod(com.aliyuncs.http.MethodType.POST);
        request.setDomain("dysmsapi.aliyuncs.com");
        request.setVersion("2017-05-25");
        request.setAction("SendSms");

        // Set request parameters
        request.putQueryParameter("PhoneNumbers", phoneNumber);  // Phone number to send SMS
        request.putQueryParameter("SignName", SIGN_NAME);        // The sign name you set in Aliyun
        request.putQueryParameter("TemplateCode", TEMPLATE_CODE); // The template code you set in Aliyun
        request.putQueryParameter("TemplateParam", "{\"code\":\"" + code + "\"}"); // The content to send in the SMS, e.g., the verification code

        try {
            // Send the SMS
            CommonResponse response = client.getCommonResponse(request);
            System.out.println(response.getData()); // Print the response data
            return response.getHttpResponse().isSuccess();  // Return true if SMS was sent successfully
        } catch (Exception e) {
            e.printStackTrace();
            return false;  // Return false if there was an error sending the SMS
        }
    }
}
