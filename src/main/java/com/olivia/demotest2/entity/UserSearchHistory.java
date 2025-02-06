package com.olivia.demotest2.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_search_history")
public class UserSearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;  // 用户ID
    private String searchTerm;  // 搜索关键词
    private LocalDateTime createdAt = LocalDateTime.now();  // 创建时间

    // Constructors, getters and setters

    public UserSearchHistory() {
    }

    public UserSearchHistory(Long userId, String searchTerm) {
        this.userId = userId;
        this.searchTerm = searchTerm;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getSearchTerm() {
        return searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "UserSearchHistory{" +
                "id=" + id +
                ", userId=" + userId +
                ", searchTerm='" + searchTerm + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
