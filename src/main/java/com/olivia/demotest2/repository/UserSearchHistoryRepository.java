package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.UserSearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserSearchHistoryRepository extends JpaRepository<UserSearchHistory, Long> {

    // 获取指定用户的搜索历史
    List<UserSearchHistory> findByUserIdOrderByCreatedAtDesc(Long userId);

    // 查找某个用户最新的搜索记录
    Optional<UserSearchHistory> findTopByUserIdOrderByCreatedAtDesc(Long userId);

    UserSearchHistory findByUserIdAndSearchTerm(Long userId, String searchTerm);

    void deleteByUserIdAndSearchTerm(Long userId, String searchTerm);

    void deleteByUserId(Long userId);
}
