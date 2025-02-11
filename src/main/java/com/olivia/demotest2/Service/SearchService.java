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
//    @Autowired
//    private CircleRepository circleRepository;

    /**
     * 根据搜索词查询活动、用户和圈子
     */
    public Map<String, Object> search(String query, int page, int size) {
        Map<String, Object> searchResults = new HashMap<>();
        Pageable pageable = PageRequest.of(page, size);

        // 搜索活动
        Page<Activity> activities = activityRepository.findByTitleContaining(query, pageable);
        searchResults.put("activities", activities);

        // 搜索用户
        Page<User> Users = userRepository.findByNicknameContaining(query, pageable);
        searchResults.put("users", Users);

        Page<PostWithUserDTO> posts = postRepository.findByTitleContaining(query, pageable);
        searchResults.put("posts", posts);

        // 搜索圈子
//        List<Circle> circles = circleRepository.findByNameContaining(query);
//        searchResults.put("circles", circles);

        return searchResults;
    }
}
