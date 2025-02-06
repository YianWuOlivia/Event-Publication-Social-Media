package com.olivia.demotest2.controller;

import com.olivia.demotest2.entity.HotSearch;
import com.olivia.demotest2.Service.HotSearchService;
import com.olivia.demotest2.Service.SearchRecService;
import com.olivia.demotest2.Service.SearchService;
import com.olivia.demotest2.Service.UserSearchHistoryService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/search")
public class SearchController {

    @Autowired
    private HotSearchService hotSearchService;

    @Autowired
    private UserSearchHistoryService userSearchHistoryService;

    @Autowired
    private SearchService searchService;

    @Autowired
    private SearchRecService searchRecService;
    /**
     * 搜索接口
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> search(@RequestParam Long userId, @RequestParam String keyword) {
        // 保存到用户搜索历史
        userSearchHistoryService.saveUserSearchHistory(userId, keyword);

        // 更新热搜记录
        hotSearchService.incrementSearchCount(keyword);

        // 调用服务方法进行搜索
        Map<String, Object> searchResults = searchService.search(keyword);
        return ResponseEntity.ok(searchResults);
    }


    /**
     * 获取热搜榜
     */
    @GetMapping("/hot")
    public ResponseEntity<List<HotSearch>> getHotSearches() {
        List<HotSearch> hotSearches = hotSearchService.getHotSearches();
        return ResponseEntity.ok(hotSearches);
    }

    /**
     * 获取用户的搜索历史
     */
    @GetMapping("/history")
    public ResponseEntity<List<String>> getUserSearchHistory(@RequestParam Long userId) {
        // Fetch the list of search terms (Strings) from the service
        List<String> history = userSearchHistoryService.getUserSearchHistory(userId);

        // Return the list of search terms as a response
        return ResponseEntity.ok(history);
    }

    @GetMapping("/suggest")
    public ResponseEntity<List<String>> suggestSearch(@RequestParam Long userId) {
        List<String> recommendations = searchRecService.getRecommendKeywords(userId);
        return ResponseEntity.ok(recommendations);
    }

    // Endpoint to delete a user's search history by userId and searchTerm
    @Transactional
    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteUserSearchHistory(
            @RequestParam Long userId,
            @RequestParam String searchTerm) {

        try {
            // Call the service to delete the search history
            userSearchHistoryService.deleteUserSearchHistory(userId, searchTerm);
            return ResponseEntity.ok("Search history deleted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error occurred while deleting search history.");
        }
    }
}
