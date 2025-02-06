package com.olivia.demotest2.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "hot_searches")
public class HotSearch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String searchTerm;  // 搜索关键词
    private int searchCount;    // 搜索次数
    private LocalDateTime createdAt = LocalDateTime.now();  // 创建时间

    // Constructors, getters and setters

    public HotSearch() {
    }

    public HotSearch(String searchTerm, int searchCount) {
        this.searchTerm = searchTerm;
        this.searchCount = searchCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSearchTerm() {
        return searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }

    public int getSearchCount() {
        return searchCount;
    }

    public void setSearchCount(int searchCount) {
        this.searchCount = searchCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "HotSearch{" +
                "id=" + id +
                ", searchTerm='" + searchTerm + '\'' +
                ", searchCount=" + searchCount +
                ", createdAt=" + createdAt +
                '}';
    }
}
