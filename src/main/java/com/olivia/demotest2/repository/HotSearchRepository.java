package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.HotSearch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HotSearchRepository extends JpaRepository<HotSearch, Long> {

    // 查找指定搜索关键词
    Optional<HotSearch> findBySearchTerm(String searchTerm);

    // 获取搜索次数最多的前10个关键词
    List<HotSearch> findTop10ByOrderBySearchCountDesc();
}