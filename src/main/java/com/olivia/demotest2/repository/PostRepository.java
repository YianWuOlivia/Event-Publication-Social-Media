package com.olivia.demotest2.repository;

import com.olivia.demotest2.dto.PostWithUserDTO;
import com.olivia.demotest2.entity.Post;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    Page<Post> findByUserId(Long userId, Pageable pageable);
    List<Post> findByTagsContaining(String tag);
    // Query to calculate heat by including the comment count for each post
    @Query("SELECT p FROM Post p " +
            "LEFT JOIN Comment c ON p.id = c.contentId " +
            "WHERE p.address = :city " +
            "GROUP BY p.id " +
            "ORDER BY (p.likes * 3 + COUNT(c.id) * 2 + p.views) DESC")
    List<Post> findTop100PostsByCityOrderByHeat(@Param("city") String city, Pageable pageable);

    // Query to get the 100 most recently created posts
    @Query("SELECT p FROM Post p ORDER BY p.createdAt DESC")
    List<Post> findTop100MostRecentPosts(Pageable pageable);

//    @Query("SELECT p FROM Post p WHERE p.title LIKE %:title% ORDER BY p.likes DESC")
    @Query("SELECT new com.olivia.demotest2.dto.PostWithUserDTO(p, u) " +
        "FROM Post p JOIN User u ON p.userId = u.id " +
        "WHERE p.title LIKE %:title%")
    Page<PostWithUserDTO> findByTitleContaining(String title, Pageable pageable);  // 根据用户名模糊查询

    Optional<Post> findById(Long id);

    @Query("SELECT p FROM Post p WHERE p.userId = :userId")
    List<Post> updateuser(@Param("userId") Long userId);

    @Query("SELECT COUNT(p) FROM Post p WHERE p.userId = :userId")
    Integer countPostsByUserId(@Param("userId") Long userId);
}

