package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.dto.ActivityDetailsDTO;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    @Query("SELECT a FROM Activity a WHERE a.creatorId = :userId")
    Page<Activity> findAllByCreatorId(@Param("userId") Long userId, Pageable pageable);

    // Custom query method to search activities based on optional filters
//    @Query("SELECT a FROM Activity a WHERE " +
//            "(LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR :keyword IS NULL) AND " +
//            "(a.category = :category OR :category IS NULL) AND " +
//            "(a.startTime BETWEEN :startTime AND :endTime OR (:startTime IS NULL AND :endTime IS NULL))")
    @Query("SELECT a FROM Activity a WHERE " +
            "(LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR :keyword IS NULL) AND " +
            "(a.category = :category OR :category IS NULL) AND " +
            "((:startTime IS NOT NULL AND :endTime IS NOT NULL AND a.startTime >= :startTime AND a.endTime <= :endTime) " +
            "OR (:startTime IS NOT NULL AND a.endTime > :startTime) " +
            "OR (:endTime IS NOT NULL AND a.startTime < :endTime) " +
            "OR (:startTime IS NULL AND :endTime IS NULL))")
    List<Activity> getActivities(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    // Query to calculate heat by including the comment count for each post
    @Query("SELECT p FROM Activity p " +
            "WHERE p.location LIKE %:city% " +  // Modify to check if location contains city
            "AND p.status = 'active' " +
            "GROUP BY p.id " +
            "ORDER BY (p.likes * 2 + p.currentParticipants * 3 + p.views) DESC")
    Page<Activity> findTop100ActivitiesByCityOrderByHeat(@Param("city") String city, Pageable pageable);

    // You can also add more custom queries if necessary
    List<Activity> findByCategory(String category);

    List<Activity> findByStartTimeAfter(LocalDateTime startTime);

    List<Activity> findByEndTimeBefore(LocalDateTime endTime);

    @Query("SELECT a FROM Activity a WHERE a.title LIKE %:title% ORDER BY a.likes DESC")
    Page<Activity> findByTitleContaining(String title, Pageable pageable);  // 根据标题模糊查询

//    @Query("SELECT e FROM Activity e WHERE " +
//            "(:category IS NULL OR e.category = :category) AND " +
//            "(:city IS NULL OR e.location LIKE %:city%) AND " +
//            "(:startDate IS NULL OR e.startTime >= :startDate) AND " +
//            "(:endDate IS NULL OR e.endTime <= :endDate) AND " +
//            "(:isFree IS NULL OR (e.price = 0 AND :isFree = TRUE)) AND " +
//            "(:isFull IS NULL OR (:isFull = TRUE AND e.currentParticipants < e.maxParticipants)) AND " +
//            "(:distance IS NULL or (6371 * acos(cos(radians(:latitude)) * cos(radians(e.latitude)) * " +
//            "cos(radians(e.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(e.latitude)))) <= :distance)")
//    List<Activity> filterEvents(String category, String city, LocalDateTime startDate, LocalDateTime endDate,
//                                Boolean isFree, Boolean isFull, Double latitude, Double longitude, Double distance);


//    @Query("SELECT new com.olivia.demotest2.dto.ActivityDetailsDTO(e, (e.maxParticipants - e.currentParticipants), " +
//            "CASE WHEN :distance = TRUE THEN (6371 * acos(cos(radians(:latitude)) * cos(radians(e.latitude)) * " +
//            "cos(radians(e.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(e.latitude)))) " +
//            "ELSE null END) " +
//            "FROM Activity e WHERE " +
//            "(:category IS NULL OR e.category = :category) AND " +
//            "(:city IS NULL OR e.location LIKE %:city%) AND " +
//            "(:startDate IS NULL OR e.startTime >= :startDate) AND " +
//            "(:endDate IS NULL OR e.endTime <= :endDate) AND " +
//            "(:isFree IS NULL OR (e.price = 0 AND :isFree = TRUE)) AND " +
//            "(:isFull IS NULL OR (:isFull = TRUE AND e.currentParticipants < e.maxParticipants)) " +
//            "ORDER BY " +
//            "CASE WHEN :distance = TRUE THEN (6371 * acos(cos(radians(:latitude)) * cos(radians(e.latitude)) * " +
//            "cos(radians(e.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(e.latitude)))) " +
//            "ELSE e.views END ASC")
//    List<ActivityDetailsDTO> filterEvents(String category, String city, LocalDateTime startDate, LocalDateTime endDate,
//                                          Boolean isFree, Boolean isFull, Boolean distance, Double latitude, Double longitude);

    @Query("SELECT new com.olivia.demotest2.dto.ActivityDetailsDTO(e, (e.maxParticipants - e.currentParticipants), " +
            "CAST ((6371 * acos(cos(radians(:latitude)) * cos(radians(e.latitude)) * " +
            "cos(radians(e.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(e.latitude)))) AS double )" +
            ") " +
            "FROM Activity e WHERE " +
            "(:category IS NULL OR e.category = :category) AND " +
            "(:city IS NULL OR e.location LIKE %:city%) AND " +
            "(:startDate IS NULL OR e.startTime >= :startDate) AND " +
            "(:endDate IS NULL OR e.endTime <= :endDate) AND " +
            "(:isFree IS NULL OR (e.price = 0 AND :isFree = TRUE)) AND " +
            "(:isFull IS NULL OR (:isFull = TRUE AND e.currentParticipants < e.maxParticipants)) " +
            "ORDER BY " +
            "CASE WHEN :distance = TRUE THEN (6371 * acos(cos(radians(:latitude)) * cos(radians(e.latitude)) * " +
            "cos(radians(e.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(e.latitude)))) " +
            "ELSE e.views END ASC")
    List<ActivityDetailsDTO> filterEvents(String category, String city, LocalDateTime startDate, LocalDateTime endDate,
                                          Boolean isFree, Boolean isFull, Boolean distance, Double latitude, Double longitude);



//    @Query("SELECT e FROM Activity e " +
//            "JOIN Category cSmall ON e.category = cSmall.name " +
//            "JOIN Category cMedium ON cSmall.parentCategoryName = cMedium.name " +
//            "WHERE " +
//            // Big Category Filtering - BigCategory is required and filters by parentCategoryName of medium categories
//            "cMedium.parentCategoryName = :bigCategory AND " +
//            // City Filtering
//            "(:city IS NULL OR e.location LIKE %:city%) AND " +
//            // Start Date Filtering
//            "(:startDate IS NULL OR e.startTime >= :startDate) AND " +
//            // End Date Filtering
//            "(:endDate IS NULL OR e.endTime <= :endDate) AND " +
//            // Free Filtering
//            "(:isFree IS NULL OR (e.price = 0 AND :isFree = TRUE)) AND " +
//            // Full Status Filtering
//            "(:isFull IS NULL OR (:isFull = TRUE AND e.currentParticipants < e.maxParticipants)) AND " +
//            // Distance Filtering
//            "(:distance IS NULL OR (6371 * acos(cos(radians(:latitude)) * cos(radians(e.latitude)) * " +
//            "cos(radians(e.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(e.latitude)))) <= :distance)")
//    List<Activity> filterActivityByBigCategory(String bigCategory, String city, LocalDateTime startDate, LocalDateTime endDate,
//                                               Boolean isFree, Boolean isFull, Double latitude, Double longitude, Double distance);


//    @Query("SELECT new com.olivia.demotest2.dto.ActivityDetailsDTO(e, (e.maxParticipants - e.currentParticipants), " +
//            "CASE WHEN :distance = TRUE THEN (6371 * acos(cos(radians(:latitude)) * cos(radians(e.latitude)) * " +
//            "cos(radians(e.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(e.latitude)))) " +
//            "ELSE null END) " +
//            "FROM Activity e " +
//            "JOIN Category cSmall ON e.category = cSmall.name " +
//            "JOIN Category cMedium ON cSmall.parentCategoryName = cMedium.name " +
//            "WHERE " +
//            // Big Category Filtering
//            "cMedium.parentCategoryName = :bigCategory AND " +
//            // City Filtering
//            "(:city IS NULL OR e.location LIKE %:city%) AND " +
//            // Start Date Filtering
//            "(:startDate IS NULL OR e.startTime >= :startDate) AND " +
//            // End Date Filtering
//            "(:endDate IS NULL OR e.endTime <= :endDate) AND " +
//            // Free Filtering
//            "(:isFree IS NULL OR (e.price = 0 AND :isFree = TRUE)) AND " +
//            // Full Status Filtering
//            "(:isFull IS NULL OR (:isFull = TRUE AND e.currentParticipants < e.maxParticipants)) " +
//            "ORDER BY " +
//            "CASE WHEN :distance = TRUE THEN (6371 * acos(cos(radians(:latitude)) * cos(radians(e.latitude)) * " +
//            "cos(radians(e.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(e.latitude)))) " +
//            "ELSE e.views END ASC")
//    List<ActivityDetailsDTO> filterActivityByBigCategory(String bigCategory, String city, LocalDateTime startDate, LocalDateTime endDate,
//                                                         Boolean isFree, Boolean isFull, Boolean distance, Double latitude, Double longitude);

    @Query("SELECT new com.olivia.demotest2.dto.ActivityDetailsDTO(e, (e.maxParticipants - e.currentParticipants), " +
            "CAST ((6371 * acos(cos(radians(:latitude)) * cos(radians(e.latitude)) * " +
            "cos(radians(e.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(e.latitude)))) AS double )" +
            ") " +
            "FROM Activity e " +
            "JOIN Category cSmall ON e.category = cSmall.name " +
            "JOIN Category cMedium ON cSmall.parentCategoryName = cMedium.name " +
            "WHERE " +
            // Big Category Filtering
            "cMedium.parentCategoryName = :bigCategory AND " +
            // City Filtering
            "(:city IS NULL OR e.location LIKE %:city%) AND " +
            // Start Date Filtering
            "(:startDate IS NULL OR e.startTime >= :startDate) AND " +
            // End Date Filtering
            "(:endDate IS NULL OR e.endTime <= :endDate) AND " +
            // Free Filtering
            "(:isFree IS NULL OR (e.price = 0 AND :isFree = TRUE)) AND " +
            // Full Status Filtering
            "(:isFull IS NULL OR (:isFull = TRUE AND e.currentParticipants < e.maxParticipants)) " +
            "ORDER BY " +
            "CASE WHEN :distance = TRUE THEN (6371 * acos(cos(radians(:latitude)) * cos(radians(e.latitude)) * " +
            "cos(radians(e.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(e.latitude)))) " +
            "ELSE e.views END ASC")
    List<ActivityDetailsDTO> filterActivityByBigCategory(String bigCategory, String city, LocalDateTime startDate, LocalDateTime endDate,
                                                         Boolean isFree, Boolean isFull, Boolean distance, Double latitude, Double longitude);




    @Query("SELECT a FROM Activity a WHERE a.id NOT IN :excludedIds ORDER BY FUNCTION('RAND')")
    List<Activity> findRandomActivitiesExcluding(@Param("excludedIds") List<Long> excludedIds, Pageable pageable);

    List<Activity> findByCreatorId(Long targetId);

    @Query("SELECT COUNT(a) FROM Activity a WHERE a.creatorId = :creatorId")
    Integer countActivitiesByCreatorId(@Param("creatorId") Long creatorId);
}
