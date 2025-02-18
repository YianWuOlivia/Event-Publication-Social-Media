package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.*;
import com.olivia.demotest2.dto.UserRelationshipDTO;
import com.olivia.demotest2.entity.HotSearch;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

    @Autowired
    private UserRelationshipService userRelationshipService;

//    将返回的 UserRelationshipDTO 对象返回给前端。
    @GetMapping("/relationship")
    public UserRelationshipDTO getRelationship(@RequestParam Long currentUserId, @RequestParam Long targetUserId) {
        return userRelationshipService.getRelationship(currentUserId, targetUserId);
    }

    /**
     * 搜索接口
     *
     * @param userId 当前用户ID
     * @param keyword 搜索关键字
     * @param page 页码
     * @param size 每页大小
     * @return 返回搜索结果和关系字段
     */
    @PostMapping
    @Operation(
            summary = "Search for content",
            description = "Allows users to search for content using a keyword, paginated by page and size. The user's search history is saved, and hot search counts are updated."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Search completed successfully, returning the search results as a paginated response.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: Invalid parameters or input.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error: An unexpected error occurred during the search.",
                    content = @Content
            )
    })
    public ResponseEntity<Map<String, Object>> search(@RequestParam @Parameter(description = "ID of the user performing the search", example = "2") Long userId,
                                                      @RequestParam @Parameter(description = "Keyword to search for", example = "Java") String keyword,
                                                      @RequestParam @Parameter(description = "Page number for pagination", example = "0") Integer page,
                                                      @RequestParam @Parameter(description = "Page size for pagination", example = "10") Integer size) {
        // 保存到用户搜索历史
        userSearchHistoryService.saveUserSearchHistory(userId, keyword);

        // 更新热搜记录
        hotSearchService.incrementSearchCount(keyword);

        // 调用服务方法进行搜索
        Map<String, Object> searchResults = searchService.search( keyword, userId, page, size);
        return ResponseEntity.ok(searchResults);

    }



    /**
     * 获取热搜列表
     * @return
     */
    @GetMapping("/hot")
    public ResponseEntity<List<HotSearch>> getHotSearches() {
        List<HotSearch> hotSearches = hotSearchService.getHotSearches();
        return ResponseEntity.ok(hotSearches);
    }

    /**
     * 获取用户的搜索历史
     * @param userId
     * @return
     */
    @GetMapping("/history")
    public ResponseEntity<List<String>> getUserSearchHistory(@RequestParam Long userId) {
        // Fetch the list of search terms (Strings) from the service
        List<String> history = userSearchHistoryService.getUserSearchHistory(userId);

        // Return the list of search terms as a response
        return ResponseEntity.ok(history);
    }

    /**
     * 获取搜索建议
     * @param userId
     * @return
     */
    @GetMapping("/suggest")
    public ResponseEntity<List<String>> suggestSearch(@RequestParam Long userId) {
        List<String> recommendations = searchRecService.getRecommendKeywords(userId);
        return ResponseEntity.ok(recommendations);
    }

    // Endpoint to delete a user's search history by userId and searchTerm

    /**
     * 删除用户的搜索历史
     * @param userId
     * @param searchTerm
     * @return
     */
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

    @Transactional
    @Operation(
            summary = "Delete all search history",
            description = "Deletes all search history for a specific user based on their user ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "All search history deleted successfully.",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: Invalid user ID or user not found.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error: An unexpected error occurred while deleting search history.",
                    content = @Content
            )
    })
    @DeleteMapping("/delete/all")
    public ResponseEntity<String> deleteSearchHistory(@RequestParam @Parameter(description = "ID of the user whose search history is to be deleted", example = "2") Long userId) {
        userSearchHistoryService.deleteAllUserSearchHistory(userId);
        return ResponseEntity.ok("All search history deleted successfully.");
    }
}
