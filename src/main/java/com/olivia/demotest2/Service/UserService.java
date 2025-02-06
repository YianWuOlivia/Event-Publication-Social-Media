package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User register(String phoneNumber, String password) {
        if (userRepository.findByPhoneNumber(phoneNumber).isPresent()) {
            throw new RuntimeException("Phone number already registered.");
        }
        User user = new User();
        user.setPhoneNumber(phoneNumber);
        user.setPassword(password);  // 实际应用中需加密处理
        return userRepository.save(user);
    }

    public Optional<User> login(String phoneNumber, String password) {
        return userRepository.findByPhoneNumber(phoneNumber)
                .filter(user -> user.getPassword().equals(password));  // Actual implementation should decrypt password
    }

    public Optional<User> getUserProfile(Long userId) {
        return userRepository.findById(userId);
    }

    public User updateUserProfile(Long userId, String nickname, String avatarUrl, String gender, LocalDateTime birthday, String location, String school, String introduction, String backgroundImage) {
        // Get the user using the updated method that returns Optional
        Optional<User> optionalUser = getUserProfile(userId);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setNickname(nickname);
            user.setAvatarUrl(avatarUrl);
            user.setUpdatedAt(LocalDateTime.now());
            user.setGender(gender);
            user.setBirthday(birthday);
            user.setLocation(location);
            user.setSchool(school);
            user.setIntroduction(introduction);
            user.setBackgroundImage(backgroundImage);

            // Save and return the updated user
            return userRepository.save(user);
        } else {
            // If user is not found, return null
            return null;
        }
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
}
