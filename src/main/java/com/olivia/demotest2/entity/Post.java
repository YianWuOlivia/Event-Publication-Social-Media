package com.olivia.demotest2.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "posts") // Specify the table name if it's different from the class name
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment ID
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "content")
    private String content;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "nickname")
    @Schema(description = "昵称", example = "Olivia")
    private String nickname;

    @Column(name = "tags")
    private String tags;

    @Column(name = "collects")
    private Integer collects;

    @Column(name = "activity_id")
    private Long activityId;

//    @Column(name = "images")
//    private String images;
    @ElementCollection
    @CollectionTable(
        name = "post_images",
        joinColumns = @JoinColumn(name = "post_id")
    )
    @Column(name = "image_url")
    private List<String> images = new ArrayList<>();  // Store image URLs in a separate table

    @Column(name = "views", nullable = false)
    private Integer views = 0;  // Default value

    @Column(name = "likes", nullable = false)
    private Integer likes = 0;  // Default value

    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt; // Set default as current timestamp

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt; // Set default as current timestamp

    @Column(name = "address", nullable = true)
    private String address;

    @Column(name = "event_date", nullable = true)
    private LocalDateTime eventDate;


}
