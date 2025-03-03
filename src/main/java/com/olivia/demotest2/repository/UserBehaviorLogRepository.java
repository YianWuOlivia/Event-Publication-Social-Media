package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.UserBehaviorLog;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserBehaviorLogRepository extends JpaRepository<UserBehaviorLog, Long> {

    // Method to find a specific user interaction log entry
    Optional<UserBehaviorLog> findByUserIdAndContentIdAndInteractionTypeAndContentType(Long userId, Long contentId, String interactionType, String contentType);

    // Method to delete user interaction logs by contentId, interactionType, and contentType
    void deleteByContentIdAndInteractionTypeAndContentType(Long contentId, String interactionType, String contentType);

    // Find all behavior logs for a specific user
    //List<UserBehaviorLog> findByUserId(Long userId);
    @Query("SELECT ubl FROM UserBehaviorLog ubl WHERE ubl.userId = :userId AND ubl.contentType = :contentType")
    List<UserBehaviorLog> findByUserIdAndContentType(@Param("userId") Long userId,
                                                     @Param("contentType") String contentType);
    // Find all collected posts by a user
    @Query("SELECT ubl.contentId FROM UserBehaviorLog ubl WHERE ubl.userId = :userId AND ubl.interactionType = :interactionType AND ubl.contentType = :contentType")
    List<Long> findByUserIdAndInteractionTypeAndContentType(@Param("userId") Long userId, @Param("interactionType") String interactionType, @Param("contentType") String contentType);

    // Query to find the distinct contentIds a user has interacted with for a certain contentType(Activity/Video/Post)
    @Query("SELECT DISTINCT u.contentId FROM UserBehaviorLog u WHERE u.userId = :userId AND u.contentType = :contentType")
    List<Long> findDistinctContentIdsByUserIdAndContentType(@Param("userId") Long userId, @Param("contentType") String contentType);

    // Query to find users who interacted with the same activities (excluding the current user)
    @Query("SELECT DISTINCT u.userId FROM UserBehaviorLog u WHERE u.contentId IN :contentIds AND u.userId != :userId AND u.contentType = :contentType")
    List<Long> findSimilarUsersByContentIds(@Param("contentIds") List<Long> contentIds, @Param("userId") Long userId, @Param("contentType") String contentType);

    // Query to find recommended activities for similar users that the current user hasn't interacted with
    @Query("SELECT DISTINCT u.contentId FROM UserBehaviorLog u WHERE u.userId IN :userIds AND u.contentId NOT IN :userContentIds AND u.contentType = 'Activity'")
    List<Long> findRecommendedActivitiesForUsers(@Param("userIds") List<Long> userIds, @Param("userContentIds") List<Long> userContentIds, @Param("contentType") String contentType);

    List<UserBehaviorLog> findByUserIdAndInteractionTypeAndContentType(@Param("userId") Long userId, @Param("interactionType") String interactionType, @Param("contentType") String contentType, Pageable pageable);
//    @Query("SELECT DISTINCT ubl.contentId FROM UserBehaviorLog ubl " +
//            "WHERE ubl.userId IN (SELECT ubl2.userId FROM UserBehaviorLog ubl2 WHERE ubl2.contentId IN :contentIds) " +
//            "AND ubl.contentId NOT IN :contentIds AND ubl.contentType = :contentType")
//    List<Long> findCollaborativeRecommendations(@Param("contentIds") List<Long> contentIds,
//                                                @Param("contentType") String contentType,
//                                                @Param("lastActivityId") Long lastActivityId,
//                                                @Param("limit") int limit);
//@Query("SELECT DISTINCT ubl.contentId FROM UserBehaviorLog ubl " +
//        "WHERE ubl.userId IN (SELECT ubl2.userId FROM UserBehaviorLog ubl2 WHERE ubl2.contentId IN :contentIds) " +
//        "AND ubl.contentId NOT IN :contentIds AND ubl.contentType = :contentType " +
//        "AND ubl.contentId > :lastActivityId " +
//        "ORDER BY ubl.contentId ASC")  // Ensure that the activity IDs are ordered
//List<Long> findCollaborativeRecommendations(@Param("contentIds") List<Long> contentIds,
//                                            @Param("contentType") String contentType,
//                                            @Param("lastActivityId") Long lastActivityId,
//                                            @Param("limit") int limit);
// Collaborative filtering query to get recommended activity IDs (excluding already recommended ones)
//@Query("SELECT DISTINCT ubl.contentId FROM UserBehaviorLog ubl " +
//        "WHERE ubl.userId IN (SELECT ubl2.userId FROM UserBehaviorLog ubl2 WHERE ubl2.contentId IN :contentIds) " +
//        "AND ubl.contentId NOT IN :lastRecommendedActivityIds " +
//        "AND ubl.contentType = :contentType " +
//        "ORDER BY ubl.contentId ASC")
//List<Long> findCollaborativeRecommendations(@Param("contentIds") List<Long> contentIds,
//                                            @Param("contentType") String contentType,
//                                            @Param("lastRecommendedActivityIds") List<Long> lastRecommendedActivityIds,
//                                            Pageable pageable);  // Pageable for limiting the results


    @Query("SELECT CASE WHEN COUNT(ubl) > 0 THEN true ELSE false END " +
            "FROM UserBehaviorLog ubl WHERE ubl.userId = :userId " +
            "AND ubl.contentId = :contentId AND ubl.interactionType = :interactionType " +
            "AND ubl.contentType = 'Activity'")
    boolean existsByUserIdAndContentIdAndInteractionTypeAndContentType(
            @Param("userId") Long userId,
            @Param("contentId") Long contentId,
            @Param("interactionType") String interactionType);

    // Repository method to find distinct content IDs by userId and contentType with pagination，看要不要DISTINCT

    @Query("SELECT  ubl.contentId FROM UserBehaviorLog ubl WHERE ubl.userId = :userId AND ubl.contentType = :contentType AND (ubl.interactionType = 'collect' OR ubl.interactionType = 'register' OR ubl.interactionType = 'cancel_registration')")
    Page<Long> findDistinctContentIdsByUserIdAndContentType2(@Param("userId") Long userId, @Param("contentType") String contentType, Pageable pageable);

    // Repository method to find content IDs by userId, interactionType, and contentType with pagination
    @Query("SELECT ubl.contentId FROM UserBehaviorLog ubl WHERE ubl.userId = :userId AND ubl.interactionType = :interactionType AND ubl.contentType = :contentType")
    Page<Long> findByUserIdAndInteractionTypeAndContentType2(@Param("userId") Long userId, @Param("interactionType") String interactionType, @Param("contentType") String contentType, Pageable pageable);


    @Query("SELECT COUNT(u) FROM UserBehaviorLog u WHERE u.userId = :userId AND u.interactionType = 'collect' AND u.contentType = :contentType")
    Integer countCollectsByUserIdAndContentType(@Param("userId") Long userId, @Param("contentType") String contentType);
}
