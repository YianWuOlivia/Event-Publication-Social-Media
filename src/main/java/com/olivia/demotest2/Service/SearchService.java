package com.olivia.demotest2.Service;

import com.olivia.demotest2.dto.PostWithUserDTO;
import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.Post;
import com.olivia.demotest2.entity.User;
import com.olivia.demotest2.repository.ActivityRepository;
import com.olivia.demotest2.repository.PostRepository;
import com.olivia.demotest2.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SearchService {

    @Autowired
    private PostRepository postRepository;
    @Autowired
    private ActivityRepository activityRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRelationshipService userRelationshipService; // 用来获取用户与当前用户之间的关系


//    @Autowired
//    private CircleRepository circleRepository;

    /**
     * 根据搜索词查询活动、用户和圈子
     */
    public Map<String, Object> search(String query,Long currentUserId, int page, int size) {
        Map<String, Object> searchResults = new HashMap<>();
        Pageable pageable = PageRequest.of(page, size);

        // 搜索活动
        Page<Activity> activities = activityRepository.findByTitleContaining(query, pageable);
        searchResults.put("activities", activities);

        // 搜索用户并为每个用户添加与当前用户的关系
//        Page<User> Users = userRepository.findByNicknameContaining(query, pageable);
//        searchResults.put("users", Users);

        Page<User> users = userRepository.findByNicknameContaining(query, pageable);
        List<Map<String, Object>> usersWithRelationship = users.stream().map(user -> {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("nickname", user.getNickname());
            userMap.put("relationship", userRelationshipService.getRelationship(currentUserId,user.getId())); // 添加关系字段
            return userMap;
        }).collect(Collectors.toList());
        searchResults.put("users", usersWithRelationship);

        Page<PostWithUserDTO> posts = postRepository.findByTitleContaining(query, pageable);
        searchResults.put("posts", posts);

        // 搜索圈子
//        List<Circle> circles = circleRepository.findByNameContaining(query);
//        searchResults.put("circles", circles);

        return searchResults;
    }
}
