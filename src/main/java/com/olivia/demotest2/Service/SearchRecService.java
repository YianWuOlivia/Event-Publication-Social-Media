package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.HotSearch;
import com.olivia.demotest2.entity.UserSearchHistory;
import com.olivia.demotest2.repository.ActivityRepository;
import com.olivia.demotest2.repository.HotSearchRepository;
import com.olivia.demotest2.repository.UserSearchHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SearchRecService {
    @Autowired
    private UserSearchHistoryRepository searchHistoryRepository;
    @Autowired
    private HotSearchRepository hotSearchRepository;
    @Autowired
    private ActivityRepository eventRepository;

    /**
     * 获取猜你想搜关键词
     */
    public List<String> getRecommendKeywords(Long userId) {
        List<String> recommendations = new ArrayList<>();

        // 1. 用户最近搜索历史
        List<String> userHistory = searchHistoryRepository.findTopByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(UserSearchHistory::getSearchTerm)
                .collect(Collectors.toList());

        // 2. 获取全局热搜榜
        List<String> hotSearches = hotSearchRepository.findTop10ByOrderBySearchCountDesc()
                .stream()
                .map(HotSearch::getSearchTerm)
                .collect(Collectors.toList());

        // 3. 协同过滤推荐：分析相似用户的搜索历史
        List<String> collaborativeRecommendations = getCollaborativeRecommendations(userId);

        // 4. 基于关键词相似度：推荐与用户搜索历史相似的关键词
        List<String> similarKeywords = getSimilarKeywords(userHistory);

        // 合并推荐结果并去重
        recommendations.addAll(userHistory); // 优先用户历史
        recommendations.addAll(hotSearches); // 加入热搜内容
        recommendations.addAll(collaborativeRecommendations); // 协同过滤推荐
        recommendations.addAll(similarKeywords); // 相似关键词推荐

        return recommendations.stream().distinct().limit(10).collect(Collectors.toList());
    }

    /**
     * 协同过滤推荐
     */
    private List<String> getCollaborativeRecommendations(Long userId) {
        // 获取其他用户的搜索历史，找到与当前用户有相似搜索习惯的用户
        List<UserSearchHistory> allHistories = searchHistoryRepository.findAll();
        Map<Long, List<String>> userHistories = new HashMap<>();

        // 将搜索记录按用户分组
        allHistories.forEach(history -> {
            userHistories.computeIfAbsent(history.getUserId(), k -> new ArrayList<>()).add(history.getSearchTerm());
        });

        // 计算与当前用户的相似度（Jaccard 相似度）
        List<String> currentUserHistory = userHistories.getOrDefault(userId, Collections.emptyList());
        Map<Long, Double> similarityScores = new HashMap<>();

        for (Map.Entry<Long, List<String>> entry : userHistories.entrySet()) {
            if (!entry.getKey().equals(userId)) {
                double similarity = calculateJaccardSimilarity(currentUserHistory, entry.getValue());
                similarityScores.put(entry.getKey(), similarity);
            }
        }

        // 获取相似用户的关键词推荐
        return similarityScores.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue())) // 按相似度排序
                .limit(3) // 取前3个最相似用户
                .flatMap(entry -> userHistories.get(entry.getKey()).stream())
                .collect(Collectors.toList());
    }

    /**
     * 计算 Jaccard 相似度
     */
    private double calculateJaccardSimilarity(List<String> list1, List<String> list2) {
        Set<String> set1 = new HashSet<>(list1);
        Set<String> set2 = new HashSet<>(list2);

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        return (double) intersection.size() / union.size();
    }

    /**
     * 基于关键词相似度推荐
     */
    private List<String> getSimilarKeywords(List<String> userHistory) {
        // 获取全局活动或搜索内容
        List<String> allKeywords = eventRepository.findAll()
                .stream()
                .map(Activity::getTitle)
                .collect(Collectors.toList());

        // 使用 Levenshtein 距离（编辑距离）计算相似度
        return userHistory.stream()
                .flatMap(keyword -> allKeywords.stream()
                        .filter(globalKeyword -> calculateLevenshteinDistance(keyword, globalKeyword) <= 3) // 编辑距离阈值
                        .map(globalKeyword -> globalKeyword))
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 计算 Levenshtein 编辑距离
     */
    private int calculateLevenshteinDistance(String str1, String str2) {
        int[][] dp = new int[str1.length() + 1][str2.length() + 1];

        for (int i = 0; i <= str1.length(); i++) {
            for (int j = 0; j <= str2.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    dp[i][j] = Math.min(dp[i - 1][j - 1] + (str1.charAt(i - 1) == str2.charAt(j - 1) ? 0 : 1),
                            Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1));
                }
            }
        }
        return dp[str1.length()][str2.length()];
    }

}
