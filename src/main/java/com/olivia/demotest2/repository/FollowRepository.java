package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.Follow;
import com.olivia.demotest2.entity.User;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {

    // Find if a user is already following another user
    Optional<Follow> findByFollowerAndFollowedUser(User follower, User followedUser);

    @Query("SELECT f.followedUser FROM Follow f " +
            "WHERE f.follower.id = :userId " +
            "AND EXISTS (SELECT 1 FROM Follow f2 WHERE f2.follower.id = f.followedUser.id AND f2.followedUser.id = :userId)")
    List<User> findAllFriendsByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(f) > 0 FROM Follow f " +
            "WHERE f.follower.id = :userId AND f.followedUser.id = :targetId " +
            "AND EXISTS (SELECT 1 FROM Follow f2 WHERE f2.follower.id = :targetId AND f2.followedUser.id = :userId)")
    boolean areMutualFriends(@Param("userId") Long userId, @Param("targetId") Long targetId);


    // 计算某个用户的粉丝数量
    @Query("SELECT COUNT(f) FROM Follow f WHERE f.followedUser.id = :userId")
    int countByFollowedUserId(@Param("userId") Long userId);

    // 查找当前用户是否已关注某个用户
    boolean existsByFollowerIdAndFollowedUserId(Long followerId, Long followedUserId);


}
