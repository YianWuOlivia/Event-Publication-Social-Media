package com.olivia.demotest2.Service;

import com.olivia.demotest2.dto.UserRelationshipDTO;
import com.olivia.demotest2.repository.FollowRepository;
import com.olivia.demotest2.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author 张卫姣
 * @Date 2025年02月17日 17:38
 * @Version 1.0
 */
@Service
public class UserRelationshipService {

    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private UserRepository userRepository;  //获取用户信息

    /**
     * 获取当前用户与目标用户的关系
     *
     * @param currentUserId 当前用户ID
     * @param targetUserId  目标用户ID
     * @return UserRelationshipDTO 包含关系信息的实体
     */
    public UserRelationshipDTO getRelationship(Long currentUserId, Long targetUserId) {
        String relationshipStatus;

        // 判断当前用户与目标用户的关系
        if (currentUserId.equals(targetUserId)) {
            relationshipStatus = "我自己";  // 如果是同一个用户，返回 "我自己"
        } else {
            // 查找当前用户是否关注了目标用户
            boolean isFollowing = followRepository.existsByFollowerIdAndFollowedUserId(currentUserId, targetUserId);

            // 查找目标用户是否关注了当前用户
            boolean isFollowed = followRepository.existsByFollowerIdAndFollowedUserId(targetUserId, currentUserId);

            // 判断关系
            if (isFollowing && isFollowed) {
                relationshipStatus = "互相关注";  // 如果两个用户互相关注
            } else if (isFollowing) {
                relationshipStatus = "已关注";  // 当前用户关注了目标用户（我关注了别人，别人没有关注我）
            } else if (isFollowed) {
                relationshipStatus = "回关";  // 目标用户关注了当前用户（别人关注了我，我没有关注别人）
            } else {
                relationshipStatus = "关注";  // 如果没有关注关系（我们都没有互相关注）
            }
        }

        // 获取目标用户的头像
        String avatar = userRepository.findById(targetUserId)
                .map(user -> user.getAvatarUrl())
                .orElse("default-avatar-url");  // 如果用户不存在，返回默认头像

        String nickname = userRepository.findById(targetUserId)
                .map(user -> user.getNickname())  // 假设 User 实体中有 getNickname 方法
                .orElse("Unknown");  // 如果用户不存在，返回 "Unknown"

        int followerCount = followRepository.countByFollowedUserId(targetUserId);  // 获取粉丝数量

        // 创建并返回 UserRelationshipDTO 对象
        return new UserRelationshipDTO(currentUserId, targetUserId, relationshipStatus,avatar, nickname, followerCount);
    }
}
