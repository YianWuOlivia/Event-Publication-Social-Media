package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.Post;
import com.olivia.demotest2.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SearchService {

    @Autowired
    private PostRepository postRepository;
    @Autowired
    private ActivityRepository activityRepository;
    @Autowired
    private UserRepository userRepository;
//    @Autowired
//    private CircleRepository circleRepository;

    /**
     * 根据搜索词查询活动、用户和圈子
     */
    public Map<String, Object> search(String query) {
        Map<String, Object> searchResults = new HashMap<>();

        // 搜索活动
        List<Activity> activities = activityRepository.findByTitleContaining(query);
        searchResults.put("activities", activities);

        // 搜索用户
        List<User> users = userRepository.findByNicknameContaining(query);
        searchResults.put("users", users);

        List<Post> posts = postRepository.findByTitleContaining(query);
        searchResults.put("posts", posts);

        // 搜索圈子
//        List<Circle> circles = circleRepository.findByNameContaining(query);
//        searchResults.put("circles", circles);

        return searchResults;
    }
}
