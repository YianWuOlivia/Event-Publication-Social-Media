package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.Tag;
import com.olivia.demotest2.entity.Video;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
    // You can add custom query methods if needed

    // Example: Find videos by userId
    List<Video> findByUserId(Long userId);

    @Query("SELECT v FROM Video v JOIN v.tags t WHERE t IN :tags AND v.id NOT IN (SELECT u.contentId FROM UserBehaviorLog u WHERE u.userId = :userId AND u.contentType = 'Video')")
    List<Video> findVideosByTagsNotSeenByUser(Long userId, Set<Tag> tags);


    @Query("SELECT v FROM Video v JOIN v.tags t WHERE v.id IN :videoIds")
    List<Video> findVideosWithTagsByIds(List<Long> videoIds);

    // Custom query to find the most popular videos (e.g., ordered by likeCount or viewCount)
    @Query("SELECT v FROM Video v ORDER BY v.viewCount DESC")
    List<Video> findMostPopularVideos(Pageable pageable);

    @Query("SELECT COUNT(v) FROM Video v WHERE v.userId = :userId")
    Integer countVideosByUserId(Long userId);
}
